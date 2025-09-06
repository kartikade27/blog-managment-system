package com.blog.service;

import java.util.List;

import com.blog.dto.CommentDTO;
import com.blog.response.CustomApiResponse;

public interface CommentService {

	CommentDTO addComment(CommentDTO commentDTO);

	List<CommentDTO> listCommentByPost(Long postId);

	List<CommentDTO> listCommnetByUser(Long userId);

	boolean isCommentOWner(Long comentId, Long userId);

	CustomApiResponse deleteComment(Long commentId);
}
