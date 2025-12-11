package com.crypto_flip.crypto.webhook;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TatumWebhookEvent {
    private String currency;          // "ETH", "BTC", ...
    private String chain;             // "ethereum-mainnet", "litecoin-core-mainnet", ...
    private String amount;            // "0.1" (as string)
    private String address;           // monitored address (yours)
    private String counterAddress;    // other side (nullable)
    private String subscriptionType;  // INCOMING_NATIVE_TX, INCOMING_FUNGIBLE_TX, ...
    private Long blockNumber;
    private String txId;
    private Boolean mempool;          // false => mined (per docs)
    private String contractAddress;   // for fungibles (ERC-20/TRC-20/SPL)
}
