package com.security.DTO;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String fullName,
        String role,
        boolean enabled,
        String provider,
        String imageUrl) {
}
