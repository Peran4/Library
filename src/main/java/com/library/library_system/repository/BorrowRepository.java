package com.library.library_system.repository;

import com.library.library_system.entity.Borrow;
import com.library.library_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA repository for Borrow entity. Provides:
 * {@code findByUserAndReturnDateIsNull} (user's active borrows),
 * {@code findByReturnDateIsNullAndDueDateBefore} (overdue borrows for scheduler),
 * {@code findByReturnDateIsNullAndDueDateBetween} (borrows due within a date range for reminder emails).
 */
@Repository
public interface BorrowRepository extends JpaRepository<Borrow, Long> {
    List<Borrow> findByUserAndReturnDateIsNull(User user);
    List<Borrow> findByReturnDateIsNullAndDueDateBefore(LocalDateTime dateTime);
    List<Borrow> findByReturnDateIsNullAndDueDateBetween(LocalDateTime start, LocalDateTime end);
}
