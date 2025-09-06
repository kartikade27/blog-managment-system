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

import com.blog.dto.TagDTO;
import com.blog.response.CustomApiResponse;
import com.blog.service.TagService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tags")
@SecurityRequirement(name = "JWT")
public class TagController {

	private TagService tagService;

	public TagController(TagService tagService) {
		super();
		this.tagService = tagService;
	}

	@Operation(summary = "Create a new tag")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Tag created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input"),
			@ApiResponse(responseCode = "403", description = "Access denied") })
	@PostMapping("/createTag")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<TagDTO> createTag(@Valid @RequestBody TagDTO tagDTO) {
		TagDTO tag = this.tagService.createTag(tagDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(tag);
	}

	@Operation(summary = "Get tag by ID")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Tag retrieved successfully"),
			@ApiResponse(responseCode = "404", description = "Tag not found") })
	@GetMapping("/getTagById/{tagId}")
	@PreAuthorize("hasAnyRole('ADMIN' , 'AUTHOR' , 'USER')")

	public ResponseEntity<TagDTO> getTagById(@PathVariable Long tagId) {
		TagDTO tagById = this.tagService.getTagById(tagId);
		return ResponseEntity.ok(tagById);
	}

	@Operation(summary = "Get all tags")
	@ApiResponse(responseCode = "200", description = "All tags retrieved successfully")
	@GetMapping("/getAllTag")
	@PreAuthorize("hasAnyRole('ADMIN' , 'AUTHOR' , 'USER')")
	public ResponseEntity<List<TagDTO>> getAllTag() {
		List<TagDTO> allTag = this.tagService.getAllTag();
		return ResponseEntity.ok(allTag);
	}

	@Operation(summary = "Search tags by name")
	@ApiResponse(responseCode = "200", description = "Tags matching name retrieved")
	@GetMapping("/searchTag")
	@PreAuthorize("hasAnyRole('ADMIN' , 'AUTHOR' , 'USER')")
	public ResponseEntity<List<TagDTO>> searchTag(@RequestParam String name) {
		List<TagDTO> searchTag = this.tagService.searchTag(name);
		return ResponseEntity.ok(searchTag);
	}

	@Operation(summary = "Delete a tag by ID")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Tag deleted successfully"),
			@ApiResponse(responseCode = "403", description = "Access denied"),
			@ApiResponse(responseCode = "404", description = "Tag not found") })
	@DeleteMapping("/deleteTag/{tagId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<CustomApiResponse> deleteTag(@PathVariable Long tagId) {
		CustomApiResponse deleteTag = this.tagService.deleteTag(tagId);
		return ResponseEntity.ok(deleteTag);
	}

}
