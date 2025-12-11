package com.crypto_flip.role.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.role.service.impl.RoleServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Role", description = "Role APIs")
@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

    private final RoleServiceImpl roleService;

    public RoleController(RoleServiceImpl roleService) {
        this.roleService = roleService;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> handleFetchRoles(){
        return roleService.handleFetchRoles();
    }
}
