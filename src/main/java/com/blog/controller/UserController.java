package com.blog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.UserDTO;
import com.blog.response.CustomApiResponse;
import com.blog.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "JWT")
public class UserController {

	private UserService userService;

	public UserController(UserService userService) {
		super();
		this.userService = userService;
	}


	@Operation(summary = "Get user by ID")
    @ApiResponses({
    	@ApiResponse(responseCode = "200", description = "User retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
	@GetMapping("/getUserById/{userId}")
	@PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.userId")
	public ResponseEntity<UserDTO> getUserByIds(@PathVariable Long userId) {
		UserDTO userById = this.userService.getUserById(userId);
		return ResponseEntity.ok(userById);
	}

	 @Operation(summary = "Update user details")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "User updated successfully"),
	        @ApiResponse(responseCode = "403", description = "Access denied"),
	        @ApiResponse(responseCode = "400", description = "Invalid input")
	    })
	@PutMapping("/updateUser/{userId}")
	@PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.userId")
	public ResponseEntity<UserDTO> updateUser(@PathVariable Long userId,
			@Valid @RequestBody UserDTO userDTO) {
		UserDTO updateUser = this.userService.updateUser(userId, userDTO);
		return ResponseEntity.ok(updateUser);
	}

	 @Operation(summary = "Get all users (Admin only)")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "All users retrieved successfully"),
	        @ApiResponse(responseCode = "403", description = "Access denied")
	    })
	@GetMapping("/getAllUser")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<UserDTO>> getAllUser() {
		List<UserDTO> allUser = this.userService.getAllUser();
		return ResponseEntity.ok(allUser);
	}

	 @Operation(summary = "Delete a user by ID")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "User deleted successfully"),
	        @ApiResponse(responseCode = "403", description = "Access denied"),
	        @ApiResponse(responseCode = "404", description = "User not found")
	    })
	@DeleteMapping("/deleteUser/{userId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CustomApiResponse> deleteUser(@PathVariable Long userId) {
		CustomApiResponse deleteUser = this.userService.deleteUser(userId);
		return ResponseEntity.ok(deleteUser);
	}

	 @Operation(summary = "Search users by name")
	    @ApiResponses({
	        @ApiResponse(responseCode = "200", description = "Matching users retrieved"),
	        @ApiResponse(responseCode = "403", description = "Access denied")
	    })
	@GetMapping("/searchUserByName")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<UserDTO>> searchUserByName(
			@RequestParam String username) {
		List<UserDTO> searchUserByName = this.userService
				.searchUserByName(username);
		return ResponseEntity.ok(searchUserByName);
	}

}
