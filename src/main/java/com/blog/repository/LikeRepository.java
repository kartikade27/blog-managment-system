package com.blog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.Like;

public interface LikeRepository extends JpaRepository<Like, Long> {

	Optional<Like> findByPost_PostIdAndUser_UserId(Long postId, Long userId);

	Long countByPost_PostId(Long postId);

	boolean existsByPost_PostIdAndUser_UserId(Long postId, Long userId);
}
