package com.crypto_flip.wallet.service;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.wallet.dto.request.TierCreationRequest;
import com.bayfi.wallet.dto.request.TierDefaults;
import com.bayfi.wallet.dto.request.TierUpdateRequest;
import com.bayfi.wallet.entity.Tier;
import org.springframework.http.ResponseEntity;

public interface TierService {
    ResponseEntity<ApiResponse> handleTierCreation(TierCreationRequest request, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleTierUpdate(int level, TierUpdateRequest request, AuthenticationIdentity authenticationIdentity);
    Tier ensureTierWithDefaults(int level, TierDefaults defaults, boolean reactivateIfInactive);
    ResponseEntity<ApiResponse> handleFetchAllTiers(AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchTier(int level, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchTierUsers(int level, Long page, Long pageSize, AuthenticationIdentity authenticationIdentity);
}
