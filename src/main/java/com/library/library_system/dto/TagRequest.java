package com.library.library_system.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for creating/updating a tag. Single field: name with {@code @NotBlank}
 * validation. Java 21 record.
 */
public record TagRequest(
        @NotBlank(message = "Nazwa tagu nie może być pusta")
        String name
)
{}
