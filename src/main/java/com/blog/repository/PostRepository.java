package com.blog.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.Post;
import com.blog.enums.PostStatus;

public interface PostRepository extends JpaRepository<Post, Long> {

	Page<Post> findByStatus(PostStatus status, Pageable pageable);

	Page<Post> findByAuthor_UserId(Long userId, Pageable pageable);

	Page<Post> findByCategory_CategoryId(Long categoryId, Pageable pageable);

	Page<Post> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);

	Long countByAuthor_UserId(Long authorId);

	List<Post> findTop5ByStatusOrderByViewsCountDesc(PostStatus status);

	List<Post> findTop10ByOrderByCreateAtDesc();

}
