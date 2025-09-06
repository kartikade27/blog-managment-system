package com.blog.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.AuthRequest;
import com.blog.dto.UserDTO;
import com.blog.response.JwtResponse;
import com.blog.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private UserService userService;

	public AuthController(UserService userService) {
		super();
		this.userService = userService;
	}

	@Operation(summary = "Register a new user and get JWT token")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "User registered successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input data") })
	@PostMapping("/registerUser")
	public ResponseEntity<JwtResponse> registerUser(@Valid @RequestBody UserDTO userDTO) {
		JwtResponse registerUser = this.userService.registerUser(userDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(registerUser);
	}

	@Operation(summary = "Login user and get JWT token")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Login successful"),
			@ApiResponse(responseCode = "401", description = "Invalid credentials") })
	@PostMapping("/loginUser")
	public ResponseEntity<JwtResponse> loginUser(@Valid @RequestBody AuthRequest authRequest) {
		JwtResponse loginUser = this.userService.loginUser(authRequest);
		return ResponseEntity.ok(loginUser);
	}

	@PostMapping("/refreshToken")
	@Operation(summary = "Get a new JWT token using refresh token")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid refresh token") })
	public ResponseEntity<JwtResponse> refreshToken(@RequestParam String refreshToken) {
		JwtResponse refreshToken2 = this.userService.refreshToken(refreshToken);
		return ResponseEntity.ok(refreshToken2);
	}

	@Operation(summary = "Validate the given token")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Token is valid or invalid"),
			@ApiResponse(responseCode = "400", description = "Invalid token input") })

	@GetMapping("/isValidateToken")
	public ResponseEntity<Boolean> isValidateToken(@RequestParam String token) {
		boolean validateToken = this.userService.isValidateToken(token);
		return ResponseEntity.ok(validateToken);
	}

}
