package com.crypto_flip.crypto.service.impl;

import com.crypto_flip.crypto.builder.TatumChainMapper;
import com.crypto_flip.crypto.dto.request.TatumSubscriptionCreateRequest;
import com.crypto_flip.crypto.dto.response.TatumSubscriptionResponse;
import com.crypto_flip.crypto.entity.AddressSubscription;
import com.crypto_flip.crypto.enums.BlockchainType;
import com.crypto_flip.crypto.enums.SubscriptionType;
import com.crypto_flip.crypto.repository.AddressSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionService.class);
    private final AddressSubscriptionRepository addressSubscriptionRepository;
    private final WebClient tatumWebClient;

    @Value("${tatum.webhook.url}")
    private String webhookUrl;

    @Value("${tatum.network:mainnet}")
    private String tatumNetwork;


    public void ensureIncomingSubscriptions(BlockchainType chain, String address){

        // 1. INCOMING_NATIVE_TX
        createIfMissing(chain, address, SubscriptionType.ADDRESS_EVENT);

//        //2. INCOMING_FUNGIBLE_TX(Skip for BTC)
//        if (TatumChainMapper.supportFungibles(chain)){
//            createIfMissing(chain, normalized, SubscriptionType.INCOMING_FUNGIBLE_TX);
//        }

        // WRITE SUBSCRIPTION FOR OTHER TYPE HERE
    }

    public void createIfMissing(BlockchainType chain, String address, SubscriptionType type){
        String chainKey = chain.name();

        if (addressSubscriptionRepository.existsByAddressAndChainAndSubscriptionType(address, chainKey, type.name())){
            logger.info("Subscription already exists: address={}  chain={} type={}", address, chainKey, type);
            return;
        }

        String tatumChain = TatumChainMapper.toTatumSymbol(chain);

        var body = TatumSubscriptionCreateRequest.builder()
                .type(type.name())
                .attr(TatumSubscriptionCreateRequest.Attr.builder()
                        .address(address)
                        .chain(tatumChain)
                        .url(webhookUrl)
                        .build())
                .build();


        TatumSubscriptionResponse response = tatumWebClient.post()
                .uri(uriBuilder -> uriBuilder.path("/v4/subscription")
                        .queryParam("type", tatumNetwork)
                        .build())
                .bodyValue(body)
                .retrieve()
                .onStatus(HttpStatusCode::isError, r->
                        r.bodyToMono(String.class).map(msg -> new RuntimeException("Tatum subscription error " + r.statusCode() + ": " + msg)))
                .bodyToMono(TatumSubscriptionResponse.class)
                .block();

        if (response == null || response.getId() == null || response.getId().isBlank()){
            throw new IllegalStateException("No subscription id returned by Tatum for " + type);
        }

        var sub = new AddressSubscription();
        sub.setAddress(address);
        sub.setChain(chainKey);
        sub.setSubscriptionType(type.name());
        sub.setWebhookUrl(webhookUrl);
        sub.setSubscriptionId(response.getId());

        addressSubscriptionRepository.save(sub);

        logger.info("Created Tatum subscription id={} address={} chain={} type={}", response.getId(), address, chainKey, type);
    }

}
