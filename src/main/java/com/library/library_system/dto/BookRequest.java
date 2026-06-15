package com.library.library_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * DTO for creating/updating a book. Contains title, description, ISBN, author
 * IDs, and tag IDs. Uses Jakarta validation ({@code @NotBlank},
 * {@code @NotEmpty}, {@code @Size}). Implemented as Java 21 record.
 */
public record BookRequest(
        @NotBlank(message = "Tytuł nie może być pusty")
        String title,

        String description,

        @NotBlank(message = "ISBN nie może być pusty")
        @Size(min = 10, max = 13, message = "ISBN musi mieć od 10 do 13 znaków")
        String isbn,

        @NotEmpty(message = "Książka musi mieć przynajmniej jednego autora")
        Set<Long> authorIds,

        Set<Long> tagIds
) {}