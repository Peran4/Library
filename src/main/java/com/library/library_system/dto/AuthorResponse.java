package com.library.library_system.dto;

/**
 * DTO returned when fetching author data: id, firstName, lastName. Java 21
 * record.
 */
public record AuthorResponse(
        Long id,
        String firstName,
        String lastName
) {}
