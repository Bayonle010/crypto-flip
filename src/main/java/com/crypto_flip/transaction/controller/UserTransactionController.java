package com.crypto_flip.transaction.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.transaction.service.TransactionService;
import com.crypto_flip.transaction.service.impl.TransactionServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "User Transactions", description = "")
@RestController
@RequestMapping("/api/v1/transactions")
public class UserTransactionController {
    private final TransactionService transactionService;

    public UserTransactionController(TransactionServiceImpl transactionService) {
        this.transactionService = transactionService;
    }


    @GetMapping("")
    public ResponseEntity<ApiResponse> handleFetchTransactionsForUser(
            @RequestParam(defaultValue = "1") long page, @RequestParam(defaultValue = "35") long pageSize,
            @RequestParam(required = false) String search,
            @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity
    ){
        return transactionService.handleFetchTransactionsForUser(page, pageSize, search, authenticationIdentity);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> handleFetchTransactionLogForUser(
            @PathVariable("id") UUID id, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return transactionService.handleFetchTransactionLogForUser(id, authenticationIdentity);
    }

}
