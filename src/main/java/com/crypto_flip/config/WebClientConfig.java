package com.crypto_flip.config;

import io.netty.channel.ChannelOption;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class WebClientConfig {

    // --- shared HttpClient (reused by all WebClients) ---
    @Bean
    public HttpClient httpClient(
            @Value("${http.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${http.response-timeout-sec:15}") int responseTimeoutSec) {

        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                .responseTimeout(Duration.ofSeconds(responseTimeoutSec))
                .compress(true); // gzip
    }

    // Tatum WebClient
    @Bean
    @Qualifier("tatumWebClient")
    public WebClient tatumWebClient(
            HttpClient httpClient,
            @Value("${tatum.base.url}") String baseUrl,
            @Value("${tatum.api.key}") String tatumApiKey) {

        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("x-api-key", tatumApiKey)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }


    //write next webclient here


}