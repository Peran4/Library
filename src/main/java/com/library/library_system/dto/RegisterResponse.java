package com.library.library_system.dto;

import com.library.library_system.enums.Role;

/**
 * DTO returned after successful registration: id, name, email, role
 * (USER by default). Java 21 record.
 */
public record RegisterResponse(
        Long id,
        String name,
        String email,
        Role role
)
{}
