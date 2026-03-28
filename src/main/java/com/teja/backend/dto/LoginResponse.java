package com.teja.backend.dto;

public record LoginResponse(
    String message,
    String token,
    AuthUserResponse user
) {
}
