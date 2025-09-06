package com.blog.dto;

import com.blog.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Data Transfer Object for updating a user")
public class UserDTO {

    @NotBlank(message = "Name is required!")
    @Schema(description = "Full name of the user", example = "John Doe")
    private String name;

    @Email(message = "Email should be valid!")
    @NotBlank(message = "Email is required!")
    @Schema(description = "Email address of the user", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Password for user authentication (optional)", example = "StrongPass@123")
    private String password; // optional for update

    @Schema(description = "Role assigned to the user", example = "AUTHOR")
    private Role role;
}
