package com.library.library_system.repository;

import com.library.library_system.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA repository for Tag entity. Provides standard CRUD operations inherited from
 * {@link JpaRepository}.
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

}
