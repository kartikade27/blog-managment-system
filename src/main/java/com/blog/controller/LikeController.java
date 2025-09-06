package com.blog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blog.config.CustomUserDetail;
import com.blog.service.LikeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/likes")
@SecurityRequirement(name = "JWT") 
public class LikeController {

	private LikeService likeService;

	public LikeController(LikeService likeService) {
		super();
		this.likeService = likeService;
	}

	@Operation(summary = "Like a post")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Post liked successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
	@PostMapping("/likePost/{postId}")
	@PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
	public ResponseEntity<String> likePost(@PathVariable Long postId) {

		Long userId = getCurrentUserId();
		this.likeService.likePost(postId, userId);

		return ResponseEntity.ok("Post liked");
	}
	
	
	@Operation(summary = "Unlike a post")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Post unliked successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
	@DeleteMapping("/unlike/{postId}")
	@PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
	public ResponseEntity<String> unLikePost(@PathVariable Long postId) {

		Long userId = getCurrentUserId();

		this.likeService.unLikePost(postId, userId);

		return ResponseEntity.ok("unliked post");

	}

	@Operation(summary = "Get like count for a post")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Like count retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Post not found")
    })
	@GetMapping("/likeCount/{postId}")
	@PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
	public ResponseEntity<Long> getCountLike(@PathVariable Long postId) {
		long countLike = this.likeService.getCountLike(postId);
		return ResponseEntity.ok(countLike);
	}

	private Long getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		CustomUserDetail principal = (CustomUserDetail) authentication.getPrincipal();
		return principal.getUserId();
	}

}
