package com.library.library_system.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for creating/updating an author with firstName and lastName. Uses
 * {@code @NotBlank} validation. Java 21 record.
 */
public record AuthorRequest(
        @NotBlank(message = "First name can't be empty: ")
        String firstName,

        @NotBlank(message = "Last name can't be empty: ")
        String lastName
)
{}
