package com.crypto_flip.crypto.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service("WebhookService")
public class WebhookService {
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private final ObjectMapper objectMapper;

    public void handle(String rawBody){

        logger.info("webhook request ---->>>>  {}", rawBody);
        TatumWebhookEvent tatumWebhookEvent;
        try{
            tatumWebhookEvent = objectMapper.readValue(rawBody, TatumWebhookEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid webhook payload: " + e.getMessage(), e);
        }

        if ("INCOMING_NATIVE_TX".equals(tatumWebhookEvent.getSubscriptionType())){


        }
    }




}
