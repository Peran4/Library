package com.library.library_system.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO for borrowing a book. Contains bookId and borrowDays (must be 3-30,
 * validated in the service layer). Java 21 record.
 */
public record BorrowRequest(
        @NotNull(message = "Musisz podać ID książki")
        Long bookId,

        @NotNull(message = "Musisz podać czas wypożyczenia w dniach")
        Integer borrowDays
) {}
