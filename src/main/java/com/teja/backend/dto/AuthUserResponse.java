package com.teja.backend.dto;

import com.teja.backend.model.User;

public record AuthUserResponse(
    Long id,
    String username,
    String role,
    String name
) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(
            user.getId(),
            user.getUsername(),
            user.getRole(),
            user.getName()
        );
    }
}
