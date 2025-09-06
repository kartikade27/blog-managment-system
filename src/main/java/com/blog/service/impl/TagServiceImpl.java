package com.blog.service.impl;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.blog.dto.TagDTO;
import com.blog.exception.ResourceAlreadyExists;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Tag;
import com.blog.repository.TagRepository;
import com.blog.response.CustomApiResponse;
import com.blog.service.TagService;

@Service
public class TagServiceImpl implements TagService {

	private ModelMapper modelMapper;

	private TagRepository tagRepository;

	public TagServiceImpl(ModelMapper modelMapper, TagRepository tagRepository) {
		super();
		this.modelMapper = modelMapper;
		this.tagRepository = tagRepository;
	}

	@Override
	public TagDTO createTag(TagDTO tagDTO) {
		Tag tag = this.modelMapper.map(tagDTO, Tag.class);
		Optional<Tag> tags = this.tagRepository.findByNameIgnoreCase(tagDTO.getName());
		if (tags.isPresent()) {
			throw new ResourceAlreadyExists("Tag Already Exists !");
		}
		Tag tagSaved = this.tagRepository.save(tag);
		return this.modelMapper.map(tagSaved, TagDTO.class);
	}

	@Override
	public TagDTO getTagById(Long tagId) {
		Tag tag = this.tagRepository.findById(tagId)
				.orElseThrow(() -> new ResourceNotFoundException("Tag not found !"));
		return this.modelMapper.map(tag, TagDTO.class);
	}

	@Override
	public List<TagDTO> getAllTag() {
		List<Tag> tagList = this.tagRepository.findAll();
		List<TagDTO> tags = tagList.stream().map((tag) -> this.modelMapper.map(tag, TagDTO.class)).toList();
		return tags;
	}

	@Override
	public List<TagDTO> searchTag(String name) {
		List<Tag> tagList = this.tagRepository.findByNameIgnoringCase(name);
		List<TagDTO> tags = tagList.stream().map((tag) -> this.modelMapper.map(tag, TagDTO.class)).toList();
		return tags;
	}

	@Override
	public CustomApiResponse deleteTag(Long tagId) {
		Tag deleteTag = this.tagRepository.findById(tagId)
				.orElseThrow(() -> new ResourceNotFoundException("Tag not found !"));
		this.tagRepository.delete(deleteTag);
		return CustomApiResponse.builder().message("Tag successfully deleted !").build();
	}

}
