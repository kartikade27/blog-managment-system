package com.blog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	List<Category> findByNameIgnoringCase(String category);

	boolean existsByNameIgnoreCase(String name);
	
}
