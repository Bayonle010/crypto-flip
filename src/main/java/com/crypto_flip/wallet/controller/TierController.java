package com.crypto_flip.wallet.controller;


import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.wallet.dto.request.TierCreationRequest;
import com.crypto_flip.wallet.dto.request.TierUpdateRequest;
import com.crypto_flip.wallet.service.TierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Tier", description = "Beneficiary endpoints")
@RestController
@RequestMapping("/api/v1/admin/tiers")
@Validated
public class TierController {
    private final TierService tierService;

    public TierController(TierService tierService) {
        this.tierService = tierService;
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> createTier(@Valid @RequestBody TierCreationRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return tierService.handleTierCreation(request, authenticationIdentity);
    }

    @PutMapping("/{level}")
    public ResponseEntity<ApiResponse> updateTier(@PathVariable int level, @Valid @RequestBody TierUpdateRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return tierService.handleTierUpdate(level, request, authenticationIdentity);
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> fetchAllTiers(@RequestAttribute("AUTH_IDENTITY")AuthenticationIdentity authenticationIdentity){
        return tierService.handleFetchAllTiers(authenticationIdentity);
    }

    @GetMapping("/{level}")
    public ResponseEntity<ApiResponse> getOne(@PathVariable int level, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity) {
        return tierService.handleFetchTier(level, authenticationIdentity);
    }

    @GetMapping("{level}/users")
    public ResponseEntity<ApiResponse> listTierUsers(
            @PathVariable int level,
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity
    ) {
        return tierService.handleFetchTierUsers(level, page, pageSize, authenticationIdentity);
    }

}
