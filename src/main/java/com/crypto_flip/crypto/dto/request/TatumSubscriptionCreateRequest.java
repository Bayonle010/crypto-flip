package com.crypto_flip.crypto.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TatumSubscriptionCreateRequest {
    private String type;
    private Attr attr;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Attr{
        private String address;
        private String chain; // Tatum expects chain like ETH, BSC, TRON, SOL, BTC
        private String url; // webhook url
    }
}
