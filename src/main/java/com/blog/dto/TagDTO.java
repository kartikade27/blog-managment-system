package com.blog.dto;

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
@Schema(description = "Data Transfer Object for blog tags")
public class TagDTO {

    @Schema(description = "Unique identifier for the tag", example = "101")
    private Long tagId;

    @NotBlank(message = "Tag name is required!")
    @Schema(description = "Name of the tag", example = "Spring Boot")
    private String name;
}
