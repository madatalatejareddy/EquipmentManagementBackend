package com.teja.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AdminUserRequest(
    @NotBlank(message = "Name is required.") String name,
    @Email(message = "Email must be valid.") @NotBlank(message = "Email is required.") String email,
    @NotBlank(message = "Username is required.") String username,
    @NotBlank(message = "Role is required.") String role,
    String password
) {
}
