package com.wedding.auth.dto;

public record OperatorProfileResponse(
        Long id,
        String username,
        String fullName,
        String role
) {
}
