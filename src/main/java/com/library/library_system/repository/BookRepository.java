package com.library.library_system.repository;

import com.library.library_system.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Book entity. Provides a custom {@code @Query} {@code findByFilters} that
 * supports optional filtering by title (LIKE), author last/first name (LIKE), and tag name
 * (exact match). Only returns books with {@code active=true}. Uses {@code CAST(:param AS string)}
 * to prevent PostgreSQL type errors with null parameters. Includes manual {@code countQuery}
 * for correct pagination with LEFT JOINs and DISTINCT.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    @Query(value = "SELECT DISTINCT b FROM Book b " +
            "LEFT JOIN b.authors a " +
            "LEFT JOIN b.tags t " +
            "WHERE b.active = true " +
            "AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', CAST(:title AS string), '%'))) " +
            "AND (:author IS NULL OR LOWER(a.lastName) LIKE LOWER(CONCAT('%', CAST(:author AS string), '%')) " +
            "OR LOWER(a.firstName) LIKE LOWER(CONCAT('%', CAST(:author AS string), '%'))) " +
            "AND (:tag IS NULL OR LOWER(t.name) = LOWER(CAST(:tag AS string)))",
            countQuery = "SELECT COUNT(DISTINCT b.id) FROM Book b " +
                    "LEFT JOIN b.authors a " +
                    "LEFT JOIN b.tags t " +
                    "WHERE b.active = true " +
                    "AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', CAST(:title AS string), '%'))) " +
                    "AND (:author IS NULL OR LOWER(a.lastName) LIKE LOWER(CONCAT('%', CAST(:author AS string), '%')) " +
                    "OR LOWER(a.firstName) LIKE LOWER(CONCAT('%', CAST(:author AS string), '%'))) " +
                    "AND (:tag IS NULL OR LOWER(t.name) = LOWER(CAST(:tag AS string)))")
    Page<Book> findByFilters(
            @Param("title") String title,
            @Param("author") String author,
            @Param("tag") String tag,
            Pageable pageable
    );
}
