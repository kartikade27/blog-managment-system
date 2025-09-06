package com.blog.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "Data Transfer Object for user comments on posts")
public class CommentDTO {

    @Schema(description = "Unique identifier for the comment", example = "1001")
    private Long commentId;

    @NotBlank(message = "Comment is required!")
    @Schema(description = "Text content of the comment", example = "This post is really insightful!")
    private String text;

    @NotNull
    @Schema(description = "ID of the post being commented on", example = "501")
    private Long postId;

    @NotNull
    @Schema(description = "ID of the user who made the comment", example = "300")
    private Long userId;

    @Schema(description = "Username of the commenter", example = "john_doe")
    private String userName;

    @Schema(description = "Timestamp when the comment was created", example = "2025-08-25T14:30:00Z")
    private Instant createAt;
}
