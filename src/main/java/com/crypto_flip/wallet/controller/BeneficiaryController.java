package com.crypto_flip.wallet.controller;


import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.wallet.dto.request.CreateBeneficiaryRequest;
import com.crypto_flip.wallet.service.BeneficiaryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Beneficiary", description = "Beneficiary endpoints")
@RestController
@RequestMapping("/api/v1/bank/beneficiaries")
@Validated
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> handleCreateBeneficiary(@Valid @RequestBody CreateBeneficiaryRequest request,
                                                               @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity identity)
    {
        return beneficiaryService.handleCreateBeneficiary(request, identity);
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> handleFetchAllUserBeneficiary(@RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity identity
    ) {
        return beneficiaryService.handleFetchAllUserBeneficiary(identity);
    }

    @DeleteMapping("/{beneficiaryId}")
    public ResponseEntity<ApiResponse> handleDeleteBeneficiary(@PathVariable("beneficiaryId") long beneficiaryId, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity identity
    ) {
        return beneficiaryService.handleDeleteBeneficiary(beneficiaryId, identity);
    }
}
