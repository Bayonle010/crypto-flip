package com.crypto_flip.transaction.service;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.transaction.entity.Transactions;
import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionStatus;
import com.crypto_flip.transaction.enums.TransactionType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

public interface TransactionService {
//    <--------- WRITE USERS TRANSACTIONS METHOD HERE ---------------------------->
    ResponseEntity<ApiResponse> handleFetchTransactionsForUser(Long page, Long pageSize, String search, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchTransactionLogForUser(UUID TransactionId, AuthenticationIdentity authenticationIdentity);



//    <-------------- WRITE ADMIN TRANSACTIONS METHOD HERE ----------------------->
    ResponseEntity<ApiResponse> handleFetchTransactionsForAdmin(Long page, Long pageSize, String category, String status, String search, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchTransactionCategories();
    ResponseEntity<ApiResponse> handleFetchTransactionStatuses();
    ResponseEntity<ApiResponse> handleFetchTransactionForAdmin(UUID transactionId, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchTransactionLogForAdmin(UUID transactionId, AuthenticationIdentity authenticationIdentity);


    Transactions createTransaction(BigDecimal amount,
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
                                   TransactionCategory transactionCategory);


    void logWalletTransaction(Transactions newTransaction);
}
