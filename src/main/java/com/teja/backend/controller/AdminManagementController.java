package com.teja.backend.controller;

import com.teja.backend.dto.AdminUserRequest;
import com.teja.backend.dto.AdminUserResponse;
import com.teja.backend.dto.EquipmentRequest;
import com.teja.backend.dto.EquipmentResponse;
import com.teja.backend.model.User;
import com.teja.backend.service.AdminManagementService;
import com.teja.backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminManagementController {

    private final AuthService authService;
    private final AdminManagementService adminManagementService;

    public AdminManagementController(
        AuthService authService,
        AdminManagementService adminManagementService
    ) {
        this.authService = authService;
        this.adminManagementService = adminManagementService;
    }

    @GetMapping("/equipment")
    public ResponseEntity<List<EquipmentResponse>> listEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.listEquipment());
    }

    @PostMapping("/equipment")
    public ResponseEntity<EquipmentResponse> createEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @Valid @RequestBody EquipmentRequest request
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.createEquipment(request));
    }

    @PutMapping("/equipment/{id}")
    public ResponseEntity<EquipmentResponse> updateEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @PathVariable Long id,
        @Valid @RequestBody EquipmentRequest request
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.updateEquipment(id, request));
    }

    @DeleteMapping("/equipment/{id}")
    public ResponseEntity<Void> deleteEquipment(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @PathVariable Long id
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        adminManagementService.deleteEquipment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> listUsers(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.listUsers());
    }

    @PostMapping("/users")
    public ResponseEntity<AdminUserResponse> createUser(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @Valid @RequestBody AdminUserRequest request
    ) {
        authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.createUser(request));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<AdminUserResponse> updateUser(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @PathVariable Long id,
        @Valid @RequestBody AdminUserRequest request
    ) {
        User currentAdmin = authService.authorizeRequest(authorizationHeader, "admin");
        return ResponseEntity.ok(adminManagementService.updateUser(id, request, currentAdmin.getId()));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
        @PathVariable Long id
    ) {
        User currentAdmin = authService.authorizeRequest(authorizationHeader, "admin");
        adminManagementService.deleteUser(id, currentAdmin.getId());
        return ResponseEntity.noContent().build();
    }
}
