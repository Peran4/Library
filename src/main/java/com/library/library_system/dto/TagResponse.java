package com.library.library_system.dto;

/**
 * DTO returned when fetching tag data: id, name. Java 21 record.
 */
public record TagResponse(
        Long id,
        String name
) {}
