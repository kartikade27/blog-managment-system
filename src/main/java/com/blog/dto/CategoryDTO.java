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
@Schema(description = "Data Transfer Object for Category")
public class CategoryDTO {

	@Schema(description = "Unique identifier of the category", example = "101")
	private Long categoryId;

	@NotBlank(message = "Category is required!")
	@Schema(description = "Name of the category", example = "Technology")
	private String name;
}
