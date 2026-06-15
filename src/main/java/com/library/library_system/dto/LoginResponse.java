package com.library.library_system.dto;

/**
 * DTO returned after successful login. Contains JWT token, user email, and
 * user role. Java 21 record.
 */
public record LoginResponse(
        String token,
        String email,
        String role
) {}
