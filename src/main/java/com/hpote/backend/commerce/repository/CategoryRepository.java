package com.hpote.backend.commerce.repository;

import com.hpote.backend.commerce.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,String> {
 Page<Category> findByIsActiveTrue(Pageable pageable);
 java.util.Optional<Category> findByNameIgnoreCase(String name);
}
