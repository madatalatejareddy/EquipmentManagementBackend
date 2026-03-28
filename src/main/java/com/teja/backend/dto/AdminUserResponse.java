package com.teja.backend.dto;

import com.teja.backend.model.User;

public record AdminUserResponse(
    Long id,
    String name,
    String email,
    String username,
    String role
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getUsername(),
            user.getRole()
        );
    }
}
