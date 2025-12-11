package com.crypto_flip.transaction.builder;

import com.crypto_flip.transaction.dto.response.TransactionResponse;
import com.crypto_flip.transaction.entity.Transactions;
import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionStatus;
import com.crypto_flip.transaction.enums.TransactionType;
import com.crypto_flip.wallet.entity.WalletTransaction;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class TransactionBuilder {

    public static TransactionResponse toDtoForAdmin(Transactions t){
        return TransactionResponse.builder()
                .id(t.getId().toString())
                .amount(t.getAmount())
                .transactionFees(t.getTransactionFees())
                .description(t.getDescription())
                .details(t.getDetails())
                .currency(t.getCurrency())
                .senderId(t.getSenderId())
                .senderName(t.getSenderName())
                .senderAccountNumber(t.getSenderAccountNumber())
                .senderAccountBalanceBefore(t.getSenderAccountBalanceBefore())
                .senderAccountBalanceAfter(t.getSenderAccountBalanceAfter())
                .receiverId(t.getReceiverId())
                .receiverName(t.getReceiverName())
                .receiverAccountNumber(t.getReceiverAccountNumber())
                .receiverAccountBalanceBefore(t.getReceiverAccountBalanceBefore())
                .receiverAccountBalanceAfter(t.getReceiverAccountBalanceAfter())
                .transactionReference(t.getTransactionReference())
                .providerReference(t.getProviderReference())
                .transactionType(t.getTransactionType())
                .transactionStatus(t.getTransactionStatus())
                .description(t.getDescription())
                .details(t.getDetails())
                .transactionCategory(t.getTransactionCategory())
                .sellingPrice(t.getSellingPrice())
                .sellingCurrency(t.getSellingCurrency())
                .buyingPrice(t.getBuyingPrice())
                .buyingCurrency(t.getBuyingCurrency())
                .units(t.getUnits())
                .token(t.getToken())
                .isLogged(t.isLogged())
                .build();
    }


    public static TransactionResponse toDtoForUser(Transactions t){
        return TransactionResponse.builder()
                .id(t.getId().toString())
                .amount(t.getAmount())
                .currency(t.getCurrency())
                .receiverId(t.getReceiverId())
                .receiverName(t.getReceiverName())
                .receiverAccountNumber(t.getReceiverAccountNumber())
                .receiverAccountBalanceBefore(t.getReceiverAccountBalanceBefore())
                .receiverAccountBalanceAfter(t.getReceiverAccountBalanceAfter())
                .transactionReference(t.getTransactionReference())
                .providerReference(t.getProviderReference())
                .transactionType(t.getTransactionType())
                .transactionStatus(t.getTransactionStatus())
                .transactionCategory(t.getTransactionCategory())
                .sellingCurrency(t.getSellingCurrency())
                .units(t.getUnits())
                .token(t.getToken())
                .description(t.getDescription())
                .details(t.getDetails())
                .isLogged(t.isLogged())
                .build();
    }


    public static Transactions buildTransaction(
            BigDecimal amount,
            String currency,
            String receiverId,
            String receiverName,
            String walletRef,
            BigDecimal balanceBefore,
            BigDecimal balanceAfter,
            String transactionReference,
            String description,
            String details,
            TransactionType transactionType,
            TransactionStatus transactionStatus,
            TransactionCategory transactionCategory) {

        return Transactions.builder()
                .amount(amount)
                .currency(currency)
                .receiverId(receiverId)
                .receiverName(receiverName)
                .receiverAccountNumber(walletRef)
                .receiverAccountBalanceBefore(balanceBefore)
                .receiverAccountBalanceAfter(balanceAfter)
                .transactionReference(transactionReference)
                .transactionType(transactionType)
                .transactionStatus(transactionStatus)
                .description(description)
                .details(details)
                .transactionCategory(transactionCategory)
                .isLogged(true)
                .build();
    }


    public static WalletTransaction buildWalletTransaction(Transactions newTransaction) {
        return WalletTransaction.builder()
                .amount(newTransaction.getAmount())
                .currency(newTransaction.getCurrency())
                .receiverId(newTransaction.getReceiverId())
                .receiverAccountNumber(newTransaction.getReceiverAccountNumber())
                .receiverAccountBalanceBefore(newTransaction.getReceiverAccountBalanceBefore())
                .receiverAccountBalanceAfter(newTransaction.getReceiverAccountBalanceAfter())
                .transactionReference(newTransaction.getTransactionReference())
                .transactionType(newTransaction.getTransactionType())
                .transactionStatus(newTransaction.getTransactionStatus())
                .transactionCategory(newTransaction.getTransactionCategory())
                .senderId(newTransaction.getSenderId())
                .senderName(newTransaction.getSenderName())
                .build();
    }





}
