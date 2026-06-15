package com.library.library_system.repository;

import com.library.library_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for User entity. Provides {@code findByEmail} (for authentication lookup)
 * and {@code existsByEmail} (for duplicate checking during registration).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
