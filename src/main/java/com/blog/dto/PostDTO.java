package com.blog.dto;

import java.time.Instant;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Schema(description = "Data Transfer Object representing a blog post")
public class PostDTO {

    @Schema(description = "Unique identifier for the post", example = "1001")
    private Long postId;

    @NotBlank(message = "Title is required!")
    @Schema(description = "Title of the post", example = "How to Build a REST API with Spring Boot")
    private String title;

    @NotBlank(message = "Content is required!")
    @Schema(description = "Main content of the post", example = "In this tutorial, we'll explore...")
    private String content;

    @Schema(description = "URL of the uploaded image", example = "https://cdn.example.com/images/post123.jpg")
    private String imgUrl;

    @NotNull(message = "Author ID is required!")
    @Schema(description = "ID of the author who created the post", example = "501")
    private Long authorId;

    @Schema(description = "Name of the author", example = "Jane Doe")
    private String authorName;

    @NotNull(message = "Category ID is required!")
    @Schema(description = "ID of the category this post belongs to", example = "301")
    private Long categoryId;

    @Schema(description = "Name of the category", example = "Technology")
    private String categoryName;

    @Schema(description = "Status of the post (e.g., DRAFT, PUBLISHED)", example = "PUBLISHED")
    private String status;

    @Schema(description = "Set of tag names associated with the post", example = "[\"Spring\", \"Java\", \"API\"]")
    private Set<String> tags;

    @Schema(description = "Set of tag IDs associated with the post", example = "[101, 102, 103]")
    private Set<Long> tagId;

    @Schema(description = "Number of times the post has been viewed", example = "245")
    private Long viewsCount;

    @Schema(description = "Timestamp when the post was created", example = "2025-08-25T14:30:00Z")
    private Instant createAt;

    @Schema(description = "Timestamp when the post was last updated", example = "2025-08-26T09:15:00Z")
    private Instant updateAt;

    @JsonIgnore
    @Schema(description = "Image file uploaded with the post (ignored in JSON)", hidden = true)
    private MultipartFile image;
}
