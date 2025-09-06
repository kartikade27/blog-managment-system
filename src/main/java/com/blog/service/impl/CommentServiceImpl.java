package com.blog.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.blog.dto.CommentDTO;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Comment;
import com.blog.models.Post;
import com.blog.models.User;
import com.blog.repository.CommentRepository;
import com.blog.repository.PostRepository;
import com.blog.repository.UserRepository;
import com.blog.response.CustomApiResponse;
import com.blog.service.CommentService;

@Service
public class CommentServiceImpl implements CommentService {

	private PostRepository postRepository;

	private UserRepository userRepository;

	private CommentRepository commentRepository;

	public CommentServiceImpl(PostRepository postRepository, UserRepository userRepository,
			CommentRepository commentRepository) {
		super();
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.commentRepository = commentRepository;

	}

	@Override
	public CommentDTO addComment(CommentDTO commentDTO) {
		Post post = this.postRepository.findById(commentDTO.getPostId())
				.orElseThrow(() -> new ResourceNotFoundException(" Post not found !"));

		User user = this.userRepository.findById(commentDTO.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found !"));

		Comment convertCommentToCommentDto = convertToCommentDto(commentDTO, post, user);

		Comment commentSaved = this.commentRepository.save(convertCommentToCommentDto);

		return convertDtoToComment(commentSaved);
	}

	@Override
	public List<CommentDTO> listCommentByPost(Long postId) {
		List<Comment> commentPost = this.commentRepository.findByPost_PostIdOrderByCreateAtDesc(postId);
		List<CommentDTO> commentDTO = commentPost.stream().map((comment) -> convertDtoToComment(comment))
				.collect(Collectors.toList());
		return commentDTO;
	}

	@Override
	public List<CommentDTO> listCommnetByUser(Long userId) {
		List<Comment> commentUser = this.commentRepository.findByUser_UserIdOrderByCreateAtDesc(userId);
		List<CommentDTO> userComment = commentUser.stream().map((comment) -> convertDtoToComment(comment))
				.collect(Collectors.toList());
		return userComment;
	}

	@Override
	public CustomApiResponse deleteComment(Long commentId) {
		Comment comment = this.commentRepository.findById(commentId)
				.orElseThrow(() -> new ResourceNotFoundException("Comment not found !"));
		this.commentRepository.delete(comment);
		return CustomApiResponse.builder().message("Comment successfully deleted...").build();
	}

	private CommentDTO convertDtoToComment(Comment comment) {
		CommentDTO commentDTO = CommentDTO.builder().commentId(comment.getCommentId()).text(comment.getText())
				.postId(comment.getPost().getPostId()).userId(comment.getUser().getUserId())
				.userName(comment.getUser().getName()).createAt(comment.getCreateAt()).createAt(Instant.now()).build();
		return commentDTO;
	}

	private Comment convertToCommentDto(CommentDTO commentDTO, Post post, User user) {

		Comment comment = Comment.builder().commentId(commentDTO.getCommentId()).text(commentDTO.getText()).post(post)
				.user(user).build();

		return comment;

	}

	@Override
	public boolean isCommentOWner(Long comentId, Long userId) {

		return this.commentRepository.existsByCommentIdAndUser_UserId(comentId, userId);
	}

}
