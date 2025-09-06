package com.blog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blog.config.CustomUserDetail;
import com.blog.dto.CommentDTO;
import com.blog.response.CustomApiResponse;
import com.blog.service.CommentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comments")
@SecurityRequirement(name = "JWT")
public class CommentController {

	private CommentService commentService;

	public CommentController(CommentService commentService) {
		super();
		this.commentService = commentService;

	}

	@Operation(summary = "Add a new comment (Authenticated users only)")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Comment created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input"),
			@ApiResponse(responseCode = "401", description = "Unauthorized") })

	@PostMapping("/addComment")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<CommentDTO> addComment(@Valid @RequestBody CommentDTO commentDTO) {
		CommentDTO comment = this.commentService.addComment(commentDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(comment);
	}


    @Operation(summary = "List all comments for a specific post")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comments retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Post not found")
    })
	@GetMapping("/listCommentByPost/{postId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<List<CommentDTO>> listCommentByPost(@PathVariable Long postId) {
		List<CommentDTO> listCommentByPost = this.commentService.listCommentByPost(postId);
		return ResponseEntity.ok(listCommentByPost);
	}

    @Operation(summary = "List all comments made by a specific user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User comments retrieved"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
	@GetMapping("/listCommnetByUser/{userId}")
	@PreAuthorize("hasAnyRole('USER','AUTHOR','ADMIN')")
	public ResponseEntity<List<CommentDTO>> listCommnetByUser(@PathVariable Long userId) {

		Long currentUserId = getCurrentUserId();

		boolean isAdminOrAuthor = hasRole("ADMIN") || hasRole("AUTHOR");

		if (!isAdminOrAuthor && !currentUserId.equals(userId)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}

		List<CommentDTO> listCommnetByUser = this.commentService.listCommnetByUser(userId);
		return ResponseEntity.ok(listCommnetByUser);
	}

    @Operation(summary = "Delete a comment by ID (Only owner or admin)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comment deleted successfully"),
        @ApiResponse(responseCode = "403", description = "You can only delete your own comment"),
        @ApiResponse(responseCode = "404", description = "Comment not found")
    })
	@DeleteMapping("/deleteComment/{commentId}")
	public ResponseEntity<CustomApiResponse> deleteComment(@PathVariable Long commentId) {

		Long currentUserId = getCurrentUserId();
		boolean admin = hasRole("ADMIN");
		if (!admin && !commentService.isCommentOWner(commentId, currentUserId)) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(CustomApiResponse.builder().message("You can only delete your own comment").build());
		}
		CustomApiResponse deleteComment = this.commentService.deleteComment(commentId);
		return ResponseEntity.ok(deleteComment);
	}

	private Long getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		CustomUserDetail principal = (CustomUserDetail) authentication.getPrincipal();
		return principal.getUserId();
	}

	private boolean hasRole(String role) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication.getAuthorities().stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_" + role));
	}

}
