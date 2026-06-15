package com.library.library_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for user registration. Contains name, email ({@code @Email}), and
 * password ({@code @Pattern} requiring uppercase, lowercase, digit, special
 * char, min 6). Java 21 record.
 */
public record RegisterRequest(
        @NotBlank(message = "Nazwa użytkownika nie może być pusta")
        String name,

        @NotBlank(message = "E-mail nie może być pusty")
        @Email(message = "Niepoprawny format adresu e-mail")
        String email,

        @NotBlank(message = "Hasło nie może być puste")
        @Pattern(
                regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!_]).{6,}$",
                message = "Hasło musi mieć minimum 6 znaków i zawierać przynajmniej jedną wielką literę, jedną małą literę, jedną cyfrę oraz jeden znak specjalny"
        )
        String password
) {}
