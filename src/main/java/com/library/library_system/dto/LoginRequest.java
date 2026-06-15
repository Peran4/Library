package com.library.library_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for login. Contains email ({@code @Email}, {@code @NotBlank}) and
 * password ({@code @NotBlank}). Java 21 record.
 */
public record LoginRequest(
        @NotBlank(message = "E-mail nie może być pusty")
        @Email(message = "Niepoprawny format adresu e-mail")
        String email,

        @NotBlank(message = "Hasło nie może być puste")
        String password
) {}
