package com.blog.service;

import java.util.List;

import com.blog.dto.CategoryDTO;
import com.blog.response.CustomApiResponse;

public interface CategoryService {
   
	 CategoryDTO createCategory(CategoryDTO categoryDTO);
	 
	 CategoryDTO getCategoryById(Long categoryId);
	 
	 List<CategoryDTO>getAllCategory();
	 
	 List<CategoryDTO>searchCategory(String name);
	 
	 CustomApiResponse deleteCategory(Long categoryId);
}
