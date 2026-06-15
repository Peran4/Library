package com.library.library_system.repository;

import com.library.library_system.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Author entity. Provides standard CRUD operations inherited from
 * {@link JpaRepository}.
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
}
