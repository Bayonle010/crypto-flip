package com.crypto_flip.transaction.dto.response;

import com.bayfi.transaction.enums.TransactionCategory;
import com.bayfi.transaction.enums.TransactionStatus;
import com.bayfi.transaction.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionResponse {

    @JsonProperty
    private String id;

    @JsonProperty("message")
    private String message;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("transactionFees")
    private BigDecimal transactionFees;

    @JsonProperty("description")
    private String description;

    @JsonProperty("details")
    private String details;



    @JsonProperty("currency")
    private String currency;

    @JsonProperty("senderId")
    private String senderId;

    @JsonProperty( "senderName")
    private String senderName;

    @JsonProperty("senderAccountNumber")
    private String senderAccountNumber;

    @JsonProperty("senderAccountBalanceBefore")
    private BigDecimal senderAccountBalanceBefore;

    @JsonProperty("senderAccountBalanceAfter")
    private BigDecimal senderAccountBalanceAfter;

    @JsonProperty("receiverId")
    private String receiverId;

    @JsonProperty("receiverName")
    private String receiverName;

    @JsonProperty("receiverAccountNumber")
    private String receiverAccountNumber;

    @JsonProperty("receiverAccountBalanceBefore")
    private BigDecimal receiverAccountBalanceBefore;

    @JsonProperty("receiverAccountBalanceAfter")
    private BigDecimal receiverAccountBalanceAfter;

    @JsonProperty("transactionReference")
    private String transactionReference;

    @JsonProperty("providerReference")
    private String providerReference;

    @JsonProperty("transactionType")
    private TransactionType transactionType;

    @JsonProperty("transactionStatus")
    private TransactionStatus transactionStatus;

    @JsonProperty("transactionCategory")
    private TransactionCategory transactionCategory;

    @JsonProperty("sellingPrice")
    private BigDecimal sellingPrice;

    @JsonProperty("sellingCurrency")
    private String sellingCurrency;

    @JsonProperty("buyingPrice")
    private BigDecimal buyingPrice;

    @JsonProperty("buyingCurrency")
    private String buyingCurrency;

    @JsonProperty("units")
    private int units;

    @JsonProperty("token")
    private String token;



    @JsonProperty("isLogged")
    private boolean isLogged;
}
