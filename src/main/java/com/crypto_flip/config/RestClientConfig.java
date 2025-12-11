package com.crypto_flip.config;

import com.crypto_flip.core.security.EncryptionProcessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    private final static Logger log = LoggerFactory.getLogger(RestClientConfig.class);
    private final EncryptionProcessor encryptionProcessor;

    public RestClientConfig(EncryptionProcessor encryptionProcessor) {
        this.encryptionProcessor = encryptionProcessor;
    }

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory(
            @Value("${http.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${http.response-timeout-ms:15000}") int responseTimeoutMs
    ) {
        HttpClient jdk = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .version(HttpClient.Version.HTTP_2)
                .build();

        var jdkFactory = new JdkClientHttpRequestFactory(jdk);
        jdkFactory.setReadTimeout(Duration.ofMillis(responseTimeoutMs));

        return new BufferingClientHttpRequestFactory(jdkFactory);
    }

    @Bean
    public RestClient.Builder restClientBuilder(ClientHttpRequestFactory factory) {
        return RestClient.builder()
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                //  Predicate over HttpStatusCode, not (req, resp)
                .defaultStatusHandler(
                        HttpStatusCode::isError,
                        //  Error handler gets (HttpRequest, ClientHttpResponse)
                        (request, response) -> {
                            var status = response.getStatusCode();   // HttpStatusCode
                            var body   = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
                            throw new RuntimeException("Upstream error " + status.value() + ": " + body);
                        }
                );
    }




    @Bean
    @Qualifier("qoreIdVerificationRestClient")
    public RestClient verificationRestClient(@Value("${verification.qoreid.base-url}") String baseUrl){
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Bean
    @Qualifier("cashConnectPaymentRestClient")
    public RestClient paymentRestClient(ClientHttpRequestFactory factory,
                                        ObjectMapper objectMapper,
                                        @Value("${payment.cash_connect.client-id}") String clientId,
                                        @Value("${payment.cash_connect.base-url}") String baseUrl) {
        return RestClient.builder()
                .requestFactory(factory)
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("client-id", clientId)
                .requestInterceptor((request, body, execution) -> {

                    // Encrypt ANY JSON request body into a JSON string payload: "<b64...>"
                    byte[] outgoingBody = body;
                    MediaType reqType = request.getHeaders().getContentType();
                    if (reqType != null && MediaType.APPLICATION_JSON.includes(reqType) && body.length > 0) {
                        String plain = new String(body, StandardCharsets.UTF_8);
                        String b64 = encryptionProcessor.encrypt(plain);
                        if (b64 == null) throw new IllegalStateException("Encryption failed");

                        // IMPORTANT: JSON **string** body (quoted), not an object
                        // This yields: "<base64...>"
                        outgoingBody = objectMapper.writeValueAsBytes(b64);

                        // keep Content-Type as application/json
                        request.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                        request.getHeaders().remove(HttpHeaders.CONTENT_LENGTH);
                        // If provider needs a hint header, uncomment:
                        // request.getHeaders().set("x-encrypted", "true");
                    }


                    var response = execution.execute(request, outgoingBody);

                    // Decrypt any encrypted response
                    byte[] respBytes = response.getBody().readAllBytes();
                    if (respBytes.length == 0) return response;

                    try {
                        String s = new String(respBytes, StandardCharsets.UTF_8).trim();
                        byte[] replacement = null;

                        // 1) {"data":"..."} envelope
                        if (!s.isEmpty() && s.startsWith("{")) {
                            var root = objectMapper.readTree(s);
                            var dn = root.get("data");
                            if (dn != null && dn.isTextual()) {
                                String plain = encryptionProcessor.decrypt(dn.asText());
                                if (plain != null) replacement = plain.getBytes(StandardCharsets.UTF_8);
                            }
                        }

                        // 2) quoted base64 JSON string
                        if (replacement == null && s.startsWith("\"") && s.endsWith("\"")) {
                            String raw = objectMapper.readValue(s, String.class);
                            String plain = encryptionProcessor.decrypt(raw);
                            if (plain != null) replacement = plain.getBytes(StandardCharsets.UTF_8);
                        }

                        // 3) raw base64 body
                        if (replacement == null && s.matches("^[A-Za-z0-9+/=\\r\\n]+$")) {
                            String plain = encryptionProcessor.decrypt(s);
                            if (plain != null) replacement = plain.getBytes(StandardCharsets.UTF_8);
                        }

                        if (replacement != null) {
                            String plain = new String(replacement, StandardCharsets.UTF_8).trim();
                            var newType = (plain.startsWith("{") || plain.startsWith("["))
                                    ? MediaType.APPLICATION_JSON : MediaType.TEXT_PLAIN;

                            var rewritten = new RewritableClientHttpResponse(response, replacement);
                            rewritten.getHeaders().setContentType(newType);
                            rewritten.getHeaders().setContentLength(replacement.length);
                            LoggerFactory.getLogger(getClass()).info(
                                    "← {} {} : decrypted {} bytes as {}",
                                    request.getMethod(), request.getURI().getPath(), replacement.length, newType
                            );
                            return rewritten;
                        }
                    } catch (Exception ex) {
                        LoggerFactory.getLogger(getClass())
                                .warn("Response decryption failed for {} {}: {}", request.getMethod(), request.getURI().getPath(), ex.toString());
                    }

                    return response;
                })
                .build();
    }

    @Bean
    @Qualifier("zeptomailRestClient")
    public RestClient zeptoMailRestClient(ClientHttpRequestFactory factory,
                                          @Value("${zeptomail.base-url}") String baseUrl,
                                          @Value("${zeptomail.token}") String token) {
        return RestClient.builder()
                .requestFactory(factory)
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .requestInterceptor((request, body, execution) -> {
                    // NOTE: header must be exactly "Authorization: Zoho-enczapikey <key>"
                    request.getHeaders().set("Authorization",  token);
                    return execution.execute(request, body);
                })
                .build();
    }


    @Bean
    @Qualifier("keysOnlyRestClient")
    public RestClient keysOnlyRestClient(RestClient.Builder builder) {
        return builder.build();
    }
}
