package com.blog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.User;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	List<User> findByRole(String role);

	List<User> findByNameContainingIgnoreCase(String name);
}
