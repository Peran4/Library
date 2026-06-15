package com.library.library_system.dto;

import java.time.LocalDateTime;

/**
 * DTO returned after borrowing/returning a book. Contains id, bookTitle,
 * userName, borrowDate, dueDate, returnDate (null if still borrowed).
 * Java 21 record.
 */
public record BorrowResponse(
        Long id,
        String bookTitle,
        String userName,
        LocalDateTime borrowDate,
        LocalDateTime dueDate,
        LocalDateTime returnDate
) {}
