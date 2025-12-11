package com.crypto_flip.wallet.controller;


import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.wallet.cashconnect.service.CashConnectService;
import com.crypto_flip.wallet.dto.request.DisbursementInitiateRequest;
import com.crypto_flip.wallet.service.BankService;
import com.crypto_flip.wallet.service.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Payment", description = "Payment endpoints")
@RestController
@RequestMapping("/api/v1/payment")
@Validated
public class PaymentController {

    private final CashConnectService cashConnectService;
    private final BankService bankService;
    private final PaymentService paymentService;

    public PaymentController(CashConnectService cashConnectService, BankService bankService, PaymentService paymentService) {
        this.cashConnectService = cashConnectService;
        this.bankService = bankService;
        this.paymentService = paymentService;
    }

    @GetMapping("/bank/list")
    public ResponseEntity<ApiResponse> fetchBankList (@RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return paymentService.handleFetchBankList(authenticationIdentity);
    }

    @GetMapping("/account/name/lookup")
    public ResponseEntity<ApiResponse> accountNameLookup(
            @RequestParam String bankCode,
            @RequestParam String accountNumber,
            @RequestAttribute("AUTH_IDENTITY")AuthenticationIdentity authenticationIdentity
    ){
        return cashConnectService.handleAccountNameLookup(bankCode, accountNumber, authenticationIdentity);
    }

    @GetMapping("/banks/search")
    public ResponseEntity<ApiResponse> searchBankByName(@RequestParam("query") String query){
        return bankService.handleSearchBankByName(query);
    }


    @GetMapping("/pool/balance")
    public ResponseEntity<ApiResponse> fetchPoolBalance(@RequestAttribute("AUTH_IDENTITY")AuthenticationIdentity authenticationIdentity){
        return cashConnectService.handleFetchPoolBalance(authenticationIdentity);
    }

    @PostMapping("/disbursement")
    public ResponseEntity<ApiResponse> disbursement(
            @RequestBody DisbursementInitiateRequest request,
            @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity auth,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return paymentService.disburse(request, auth, idempotencyKey);
    }







}
