package com.library.library_system.dto;

import java.util.Set;

/**
 * DTO returned when fetching book data. Contains id, title, description, isbn,
 * status, set of AuthorResponse, and set of TagResponse. Implemented as Java 21
 * record.
 */
public record BookResponse(
        Long id,
        String title,
        String description,
        String isbn,
        String status,
        Set<AuthorResponse> authors,
        Set<TagResponse> tags
) {}
