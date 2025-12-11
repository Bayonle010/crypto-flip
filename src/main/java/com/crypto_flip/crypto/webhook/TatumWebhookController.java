package com.crypto_flip.crypto.webhook;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/tatum")
@RequiredArgsConstructor
public class TatumWebhookController {
    private static final Logger log = LoggerFactory.getLogger(TatumWebhookController.class);
    private final WebhookService webhookService;

    public void handle(String body){
        webhookService.handle(body);
    }

}
