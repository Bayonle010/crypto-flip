package com.crypto_flip.wallet.service.impl;


import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.GenericResponse.ResponseUtil;
import com.bayfi.core.exception.ResourceNotFoundException;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.user.entity.User;
import com.bayfi.user.repositories.UserRepository;
import com.bayfi.wallet.dto.request.CreateBeneficiaryRequest;
import com.bayfi.wallet.dto.response.BeneficiaryResponse;
import com.bayfi.wallet.entity.Beneficiary;
import com.bayfi.wallet.repositories.BeneficiaryRepository;
import com.bayfi.wallet.repositories.projection.BeneficiaryProjection;
import com.bayfi.wallet.service.BeneficiaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service("beneficiaryService")
public class BeneficiaryServiceImpl implements BeneficiaryService {
    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryServiceImpl(UserRepository userRepository, BeneficiaryRepository beneficiaryRepository) {
        this.userRepository = userRepository;
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @Override
    public ResponseEntity<ApiResponse> handleCreateBeneficiary(CreateBeneficiaryRequest createBeneficiaryRequest, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new ResourceNotFoundException("user not found"));


        boolean exists = beneficiaryRepository.findByUserIdAndAccountNumberAndBankNameIgnoreCase(
                        authenticationIdentity.getId(),
                        createBeneficiaryRequest.accountNumber(),
                        createBeneficiaryRequest.bankName()
                ).isPresent();

        if (exists) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST) // 409 Conflict
                    .body(ResponseUtil.error(99, "Beneficiary with same account number and bank already exists", null, null));
        }

        Beneficiary beneficiary = Beneficiary.builder()
                .userId(authenticationIdentity.getId())
                .accountName(createBeneficiaryRequest.accountName())
                .accountNumber(createBeneficiaryRequest.accountNumber())
                .bankName(createBeneficiaryRequest.bankName())
                .bankCode(createBeneficiaryRequest.bankCode())
                .bankLogoUrl(createBeneficiaryRequest.bankLogoUrl())
                .build();

        beneficiaryRepository.save(beneficiary);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Beneficiary created successfully", "Success", null));
    }

    @Override
    public ResponseEntity<ApiResponse> handleFetchAllUserBeneficiary(AuthenticationIdentity auth) {
        User user = userRepository.findById(UUID.fromString(auth.getId())).orElseThrow(() -> new ResourceNotFoundException("user not found"));

        List<BeneficiaryProjection> rows = beneficiaryRepository.findAllByUserIdProjected(user.getId().toString());

        // If you need a DTO class BeneficiaryResponse, map it directly (1:1 field copy)
        List<BeneficiaryResponse> response = rows.stream()
                .map(p -> new BeneficiaryResponse(
                        p.getId(),
                        p.getAccountName(),
                        p.getAccountNumber(),
                        p.getBankName(),
                        p.getBankCode(),
                        p.getBankLogoUrl()))
                .toList();

        return ResponseEntity.ok(ResponseUtil.success(0, "Beneficiaries retrieved successfully", response, null));
    }


    @Override
    public ResponseEntity<ApiResponse> handleDeleteBeneficiary(long beneficiaryId, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(() -> new ResourceNotFoundException("user not found"));

        Beneficiary beneficiaryToBeDeleted = beneficiaryRepository.findById(beneficiaryId).orElseThrow(() -> new ResourceNotFoundException("beneficiary not found"));

        if (!beneficiaryToBeDeleted.getUserId().equals(authenticationIdentity.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to delete beneficiary", null, null));
        }

        beneficiaryRepository.deleteById(beneficiaryToBeDeleted.getId());

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Beneficiary deleted successfully", null, null));
    }
}
