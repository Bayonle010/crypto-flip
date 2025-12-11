package com.crypto_flip.wallet.service;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.wallet.dto.request.CreateBeneficiaryRequest;
import org.springframework.http.ResponseEntity;

public interface BeneficiaryService {

    ResponseEntity<ApiResponse> handleCreateBeneficiary(CreateBeneficiaryRequest createBeneficiaryRequest, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchAllUserBeneficiary(AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleDeleteBeneficiary(long beneficiaryId, AuthenticationIdentity authenticationIdentity);
}
