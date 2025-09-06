package com.blog.service.impl;

import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.blog.dto.CategoryDTO;
import com.blog.exception.ResourceAlreadyExists;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Category;
import com.blog.repository.CategoryRepository;
import com.blog.response.CustomApiResponse;
import com.blog.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

	private CategoryRepository categoryRepository;

	private ModelMapper modelMapper;

	public CategoryServiceImpl(CategoryRepository categoryRepository, ModelMapper modelMapper) {
		super();
		this.categoryRepository = categoryRepository;
		this.modelMapper = modelMapper;
		
	}

	@Override
	public CategoryDTO createCategory(CategoryDTO categoryDTO) {
		Category category = this.modelMapper.map(categoryDTO, Category.class);
		if (this.categoryRepository.existsByNameIgnoreCase(categoryDTO.getName())) {
			throw new ResourceAlreadyExists("Category Already Exists !");
		}
		Category categorySaved = this.categoryRepository.save(category);
		return this.modelMapper.map(categorySaved, CategoryDTO.class);
	}

	@Override
	public CategoryDTO getCategoryById(Long categoryId) {
		Category category = this.categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found !"));

		return this.modelMapper.map(category, CategoryDTO.class);
	}

	@Override
	public List<CategoryDTO> getAllCategory() {
		List<Category> categories = this.categoryRepository.findAll();
		List<CategoryDTO> categoriesDTO = categories.stream()
				.map((category) -> this.modelMapper.map(category, CategoryDTO.class)).toList();
		return categoriesDTO;
	}

	@Override
	public List<CategoryDTO> searchCategory(String name) {
		List<Category> byNameIgnoringCase = this.categoryRepository.findByNameIgnoringCase(name);
		if (byNameIgnoringCase.isEmpty()) {
			throw new ResourceNotFoundException("not found !");
		}

		List<CategoryDTO> categorySearch = byNameIgnoringCase.stream()
				.map((search) -> this.modelMapper.map(search, CategoryDTO.class)).toList();
		return categorySearch;
	}

	@Override
	public CustomApiResponse deleteCategory(Long categoryId) {
		Category category = this.categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found !"));
		this.categoryRepository.delete(category);
		return CustomApiResponse.builder().message("Category Successfully deleted !").build();
	}

}
