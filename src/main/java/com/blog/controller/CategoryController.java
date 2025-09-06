package com.blog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blog.dto.CategoryDTO;
import com.blog.response.CustomApiResponse;
import com.blog.service.CategoryService;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categories")
@SecurityRequirement(name = "JWT")
public class CategoryController {

	private CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		super();
		this.categoryService = categoryService;
	}

	@Operation(summary = "Create a new category (Admin only)")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Category created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input"),
			@ApiResponse(responseCode = "403", description = "Access denied") })

	@PostMapping("/createCategory")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CategoryDTO> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
		CategoryDTO category = this.categoryService.createCategory(categoryDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(category);
	}

	@Operation(summary = "Get category by ID")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Category found"),
			@ApiResponse(responseCode = "404", description = "Category not found") })

	@GetMapping("/getCategoryById/{categoryId}")
	@PreAuthorize("hasAnyRole('ADMIN' , 'AUTHOR' , 'USER')")
	public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long categoryId) {
		CategoryDTO categoryById = this.categoryService.getCategoryById(categoryId);
		return ResponseEntity.ok(categoryById);
	}

	@Operation(summary = "Retrieve all categories")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "List of all categories") })

	@GetMapping("/getAllCategory")
	
	public ResponseEntity<List<CategoryDTO>> getAllCategory() {
		List<CategoryDTO> allCategory = this.categoryService.getAllCategory();
		return ResponseEntity.ok(allCategory);
	}
	
	@Operation(summary = "Search categories by name")
    @ApiResponses({
    	@ApiResponse(responseCode = "200", description = "Search results"),
    	@ApiResponse(responseCode = "400", description = "Invalid name parameter")
    })
	
	@GetMapping("/searchCategory")
	public ResponseEntity<List<CategoryDTO>> searchCategory(@RequestParam String name) {
		List<CategoryDTO> searchCategory = this.categoryService.searchCategory(name);
		return ResponseEntity.ok(searchCategory);
	}
	
	@Operation(summary = "Delete category by ID (Admin only)")
    @ApiResponses({
    	@ApiResponse(responseCode = "200", description = "Category deleted"),
    	@ApiResponse(responseCode = "404", description = "Category not found"),
    	@ApiResponse(responseCode = "403", description = "Access denied")
    })

	@DeleteMapping("/deleteCategory/{categoryId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CustomApiResponse> deleteCategory(@PathVariable Long categoryId) {
		CustomApiResponse deleteCategory = this.categoryService.deleteCategory(categoryId);
		return ResponseEntity.ok(deleteCategory);
	}

}
