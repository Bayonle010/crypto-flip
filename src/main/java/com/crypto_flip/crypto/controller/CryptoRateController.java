package com.crypto_flip.crypto.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.crypto.service.CryptoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cryptocurrency", description = "crypto endpoints")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/crypto")
public class CryptoRateController {
    private final CryptoService cryptoService;

    @PostMapping("/usd-ngn")
    public ResponseEntity<ApiResponse> createUsdToNgnRateForCrypto(@Valid  @RequestBody CryptoRateRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return cryptoService.handleCreateUsdToNgnRate(request, authenticationIdentity);
    }

    @GetMapping("/usd-ngn")
    public ResponseEntity<ApiResponse> fetchLatestUsdToNgnRateForCrypto(){
        return cryptoService.handleFetchLatestUsdToNgnRate();
    }
}
