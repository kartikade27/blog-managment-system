package com.blog.controller;

import java.util.List;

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
import com.blog.dto.FollowDTO;
import com.blog.service.FollowService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/follows")
@SecurityRequirement(name = "JWT")
public class FollowController {

	private FollowService followService;

	public FollowController(FollowService followService) {
		super();
		this.followService = followService;
	}

	@Operation(summary = "Follow a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Followed successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
	@PostMapping("/follow/{followingId}")
	@PreAuthorize("hasAnyRole('USER','AUTHOR','ADMIN')")
	public ResponseEntity<String> followUser(@PathVariable Long followingId) {

		Long followerId = getCurrentUserId();

		this.followService.followUser(followerId, followingId);

		return ResponseEntity.ok("Followed successfully");
	}

	 @Operation(summary = "Unfollow a user")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Unfollowed successfully"),
	        @ApiResponse(responseCode = "403", description = "Access denied")
	    })
	@DeleteMapping("/unfollow/{followingId}")
	@PreAuthorize("hasAnyRole('USER','AUTHOR','ADMIN')")
	public ResponseEntity<String> unfollowUser(@PathVariable Long followingId) {

		Long followerId = getCurrentUserId();

		this.followService.unfollowUser(followerId, followingId);

		return ResponseEntity.ok("unfollowed successfully ");
	}

	 @Operation(summary = "Get followers of a user")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Followers retrieved successfully"),
	        @ApiResponse(responseCode = "404", description = "User not found")
	    })
	@GetMapping("/getFollowers/{userId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<List<FollowDTO>> getFollowers(@PathVariable Long userId) {
		List<FollowDTO> followers = this.followService.getFollowers(userId);
		return ResponseEntity.ok(followers);
	}

	 @Operation(summary = "Get users followed by a user")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Following list retrieved successfully"),
	        @ApiResponse(responseCode = "404", description = "User not found")
	    })
	@GetMapping("/getFollowing/{userId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<List<FollowDTO>> getFollowing(@PathVariable Long userId) {
		List<FollowDTO> following = this.followService.getFollowing(userId);
		return ResponseEntity.ok(following);
	}

	 @Operation(summary = "Get follower count of a user")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Follower count retrieved"),
	        @ApiResponse(responseCode = "404", description = "User not found")
	    })
	@GetMapping("/getFollowerCount/{userId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<Long> getFollowerCount(@PathVariable Long userId) {
		long followerCount = this.followService.getFollowerCount(userId);
		return ResponseEntity.ok(followerCount);
	}

	 @Operation(summary = "Get following count of a user")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Following count retrieved"),
	        @ApiResponse(responseCode = "404", description = "User not found")
	    })
	@GetMapping("/getFollowingCount/{userId}")
	@PreAuthorize("permitAll()")
	public ResponseEntity<Long> getFollowingCount(@PathVariable Long userId) {
		long followingCount = this.followService.getFollowingCount(userId);
		return ResponseEntity.ok(followingCount);
	}

	private Long getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		CustomUserDetail principal = (CustomUserDetail) authentication.getPrincipal();
		return principal.getUserId();
	}

}
