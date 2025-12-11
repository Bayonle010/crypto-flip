package com.crypto_flip.transaction.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.transaction.service.TransactionService;
import com.crypto_flip.transaction.service.impl.TransactionServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Admin Transactions", description = "")
@RestController
@RequestMapping("/api/v1/admin/transactions")
public class AdminTransactionController {

    private final TransactionService transactionService;

    public AdminTransactionController(TransactionServiceImpl transactionService) {
        this.transactionService = transactionService;
    }


    @GetMapping("")
    public ResponseEntity<ApiResponse> handleFetchTransactionsForAdmin(
            @RequestParam(defaultValue = "1") long page, @RequestParam(defaultValue = "35") long pageSize,
            @RequestParam(defaultValue = "all") String category, @RequestParam(defaultValue = "all") String status,
            @RequestParam(required = false) String search,
            @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity
    ){
        return transactionService.handleFetchTransactionsForAdmin(page, pageSize, category, status, search, authenticationIdentity);
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse> handleFetchTransactionCategories(){
        return transactionService.handleFetchTransactionCategories();
    }

    @GetMapping("/statuses")
    public ResponseEntity<ApiResponse> handleFetchTransactionStatuses(){
        return transactionService.handleFetchTransactionStatuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> handleFetchTransaction(@Valid  @PathVariable("id") UUID id, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return transactionService.handleFetchTransactionForAdmin(id, authenticationIdentity);
    }

    @GetMapping("/{id}/log")
    public ResponseEntity<ApiResponse> handleFetchTransactionLog(@PathVariable("id") UUID id, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return transactionService.handleFetchTransactionLogForAdmin(id, authenticationIdentity);
    }
}
