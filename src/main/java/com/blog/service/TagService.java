package com.blog.service;

import java.util.List;

import com.blog.dto.TagDTO;
import com.blog.response.CustomApiResponse;

public interface TagService {

	TagDTO createTag(TagDTO tagDTO);

	TagDTO getTagById(Long tagId);

	List<TagDTO> getAllTag();

	List<TagDTO> searchTag(String name);

	CustomApiResponse deleteTag(Long tagId);
}
