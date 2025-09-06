package com.blog.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.PostDTO;
import com.blog.response.CustomApiResponse;
import com.blog.service.PostService;
import com.blog.utils.PaginateResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
@SecurityRequirement(name = "JWT")
public class PostController {

	private PostService postService;

	public PostController(PostService postService) {
		super();
		this.postService = postService;
	}

	@Operation(summary = "Create a new post")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Post created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input"),
			@ApiResponse(responseCode = "403", description = "Access denied") })
	@PostMapping("/createPost")
	@PreAuthorize("hasAnyRole('ADMIN' , 'AUTHOR')")
	public ResponseEntity<PostDTO> createPost(@Valid @ModelAttribute PostDTO postDTO) throws IOException {
		PostDTO post = this.postService.createPost(postDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(post);
	}

	@Operation(summary = "Get post by ID")
	@ApiResponse(responseCode = "200", description = "Post retrieved successfully")
	@GetMapping("/getPostById/{postId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<PostDTO> getPostById(@PathVariable Long postId) {
		PostDTO postById = this.postService.getPostById(postId);
		return ResponseEntity.ok(postById);
	}

	@Operation(summary = "Get all posts with pagination")
	@ApiResponse(responseCode = "200", description = "Posts retrieved successfully")
	@GetMapping("/getAllPost")
	@PreAuthorize("permitAll()")
	public ResponseEntity<PaginateResponse<PostDTO>> getAllPost(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		PaginateResponse<PostDTO> allPost = this.postService.getAllPost(page, size);
		return ResponseEntity.ok(allPost);
	}

	@Operation(summary = "Get posts by status")
	@ApiResponse(responseCode = "200", description = "Posts filtered by status")
	@GetMapping("/getPostByStatus")
	@PreAuthorize("hasRole('ADMIN') or hasRole('AUTHOR')")
	public ResponseEntity<PaginateResponse<PostDTO>> getPostByStatus(@RequestParam String status,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		PaginateResponse<PostDTO> postByStatus = this.postService.getPostByStatus(status, page, size);
		return ResponseEntity.ok(postByStatus);
	}

	@Operation(summary = "Get posts by author")
	@ApiResponse(responseCode = "200", description = "Posts by author retrieved")
	@GetMapping("/getPostByAuthor/{authorId}")
	@PreAuthorize("hasRole('ADMIN') or (hasRole('AUTHOR') and authentication.principal.id == #authorId)")
	public ResponseEntity<PaginateResponse<PostDTO>> getPostByAuthor(@PathVariable Long authorId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		PaginateResponse<PostDTO> postByAuthor = this.postService.getPostByAuthor(authorId, page, size);
		return ResponseEntity.ok(postByAuthor);
	}

	@Operation(summary = "Get posts by category")
	@ApiResponse(responseCode = "200", description = "Posts by category retrieved")
	@GetMapping("/getPostByCategory/{categoryId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<PaginateResponse<PostDTO>> getPostByCategory(@PathVariable Long categoryId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		PaginateResponse<PostDTO> postByCategory = this.postService.getPostByCategory(categoryId, page, size);
		return ResponseEntity.ok(postByCategory);
	}

	@Operation(summary = "Search posts by title")
	@ApiResponse(responseCode = "200", description = "Posts matching title retrieved")
	@GetMapping("/searchPostByTitle")
	@PreAuthorize("permitAll()")
	public ResponseEntity<PaginateResponse<PostDTO>> searchPostByTitle(@RequestParam String keyword,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
		PaginateResponse<PostDTO> searchPostByTitle = this.postService.searchPostByTitle(keyword, page, size);
		return ResponseEntity.ok(searchPostByTitle);
	}

	@Operation(summary = "Get top 10 recent posts")
	@ApiResponse(responseCode = "200", description = "Recent posts retrieved")
	@GetMapping("/getTop10RecentPosts")
	@PreAuthorize("permitAll()")
	public ResponseEntity<List<PostDTO>> getTop10RecentPosts() {
		List<PostDTO> top10RecentPosts = this.postService.getTop10RecentPosts();
		return ResponseEntity.ok(top10RecentPosts);
	}

	@Operation(summary = "Get top viewed posts")
	@ApiResponse(responseCode = "200", description = "Top viewed posts retrieved")
	@GetMapping("/getTopViewedPost")
	@PreAuthorize("permitAll()")
	public ResponseEntity<List<PostDTO>> getTopViewedPost() {
		List<PostDTO> topViewedPost = this.postService.getTopViewedPost();
		return ResponseEntity.ok(topViewedPost);
	}

	@Operation(summary = "Update a post")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Post updated successfully"),
			@ApiResponse(responseCode = "403", description = "Access denied") })
	@PutMapping("/updatePost/{postId}")
	@PreAuthorize("haRole('ADMIN') or (hasRole('AUTHOR') and @postSecurity.isPostOwner(#postId , authentication.principal.userId))")
	public ResponseEntity<PostDTO> updatePost(@PathVariable Long postId, @Valid @ModelAttribute PostDTO postDTO)
			throws IOException {
		PostDTO updatePost = this.postService.updatePost(postId, postDTO);
		return ResponseEntity.ok(updatePost);
	}

	@Operation(summary = "Delete a post")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Post deleted successfully"),
			@ApiResponse(responseCode = "403", description = "Access denied") })
	@DeleteMapping("/deletePost/{postId}")
	@PreAuthorize("haRole('ADMIN') or (hasRole('AUTHOR') and @postSecurity.isPostOwner(#postId , authentication.principal.userId))")
	public ResponseEntity<CustomApiResponse> deletePost(@PathVariable Long postId) throws IOException {
		CustomApiResponse deletePost = this.postService.deletePost(postId);
		return ResponseEntity.ok(deletePost);
	}

	@Operation(summary = "Increment view count for a post")
	@ApiResponse(responseCode = "200", description = "View count incremented")
	@PostMapping("/incrementViewCount/{postId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<Void> incrementViewCount(Long postId) {

		this.postService.incrementViewCount(postId);
		return ResponseEntity.ok().build();
	}

	@Operation(summary = "Approve a post")
	@ApiResponse(responseCode = "200", description = "Post approved")
	@PatchMapping("/postApproved/{postId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CustomApiResponse> postApproved(@PathVariable Long postId) {
		CustomApiResponse approvedPost = this.postService.approvedPost(postId);
		return ResponseEntity.ok(approvedPost);
	}

	@Operation(summary = "Reject a post")
	@ApiResponse(responseCode = "200", description = "Post rejected")
	@PatchMapping("/postRejected/{postId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CustomApiResponse> postRejected(@PathVariable Long postId) {
		CustomApiResponse rejectPost = this.postService.rejectPost(postId);
		return ResponseEntity.ok(rejectPost);
	}

}
