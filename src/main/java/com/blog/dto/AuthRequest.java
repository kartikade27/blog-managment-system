package com.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Authentication request containing user credentials")
public class AuthRequest {

	@NotBlank(message = "Email is required!")
	@Email(message = "Email should be valid!")
	@Schema(description = "User's email address", example = "user@example.com", required = true)
	private String email;

	@NotBlank(message = "Password is required!")
	@Schema(description = "User's password", example = "securePassword123", required = true)
	private String password;
}
