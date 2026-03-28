package com.teja.backend.controller;

import com.teja.backend.dto.AuthUserResponse;
import com.teja.backend.dto.LoginRequest;
import com.teja.backend.dto.LoginResponse;
import com.teja.backend.model.User;
import com.teja.backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, AuthUserResponse>> me(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader
    ) {
        User user = authService.authorizeRequest(authorizationHeader, null);
        return ResponseEntity.ok(Map.of("user", AuthUserResponse.from(user)));
    }
}
