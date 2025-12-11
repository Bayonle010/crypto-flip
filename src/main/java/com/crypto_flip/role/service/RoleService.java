package com.crypto_flip.role.service;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface RoleService {
    ResponseEntity<ApiResponse> handleFetchRoles();
}
