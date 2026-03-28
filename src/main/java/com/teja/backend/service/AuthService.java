package com.teja.backend.service;

import com.teja.backend.dto.AuthUserResponse;
import com.teja.backend.dto.LoginRequest;
import com.teja.backend.dto.LoginResponse;
import com.teja.backend.exception.ApiException;
import com.teja.backend.model.User;
import com.teja.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        String role = request.role().trim().toLowerCase();
        User user = userRepository
            .findByUsernameAndRoleAndActiveTrue(request.username().trim(), role)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials or role."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials or role.");
        }

        return new LoginResponse(
            "Login successful.",
            jwtService.generateToken(user),
            AuthUserResponse.from(user)
        );
    }

    public User authorizeRequest(String authorizationHeader, String requiredRole) {
        String token = extractBearerToken(authorizationHeader);
        Long userId = jwtService.parseUserId(token);

        User user = userRepository
            .findById(userId)
            .filter(User::getActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found."));

        if (requiredRole != null && !requiredRole.equals(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You do not have access to this resource.");
        }

        return user;
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Access token is required.");
        }

        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired token.");
        }

        String token = authorizationHeader.substring(7).trim();
        if (token.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Access token is required.");
        }

        return token;
    }
}
