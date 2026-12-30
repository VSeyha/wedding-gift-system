package com.wedding.auth.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInMs,
        OperatorProfileResponse operator
) {
}
