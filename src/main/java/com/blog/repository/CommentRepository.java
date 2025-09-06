package com.blog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	List<Comment> findByPost_PostIdOrderByCreateAtDesc(Long postId);

	List<Comment> findByUser_UserIdOrderByCreateAtDesc(Long userId);

	boolean existsByCommentIdAndUser_UserId(Long commentId, Long userId);

	Long countByPost_PostId(Long postId);
}
