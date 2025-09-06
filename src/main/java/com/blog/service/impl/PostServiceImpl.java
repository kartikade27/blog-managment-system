package com.blog.service.impl;

import java.io.IOException;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.blog.dto.PostDTO;
import com.blog.enums.PostStatus;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Category;
import com.blog.models.Post;
import com.blog.models.Tag;
import com.blog.models.User;
import com.blog.repository.CategoryRepository;
import com.blog.repository.PostRepository;
import com.blog.repository.TagRepository;
import com.blog.repository.UserRepository;
import com.blog.response.CustomApiResponse;
import com.blog.service.PostService;
import com.blog.utils.PaginateResponse;

@Service
public class PostServiceImpl implements PostService {

	private UserRepository userRepository;

	private PostRepository postRepository;

	private TagRepository tagRepository;

	private CategoryRepository categoryRepository;

	private ModelMapper modelMapper;

	private ImageServiceImpl imageServiceImpl;

	public PostServiceImpl(UserRepository userRepository, PostRepository postRepository, TagRepository tagRepository,
			CategoryRepository categoryRepository, ModelMapper modelMapper, ImageServiceImpl imageServiceImpl) {
		super();
		this.userRepository = userRepository;
		this.postRepository = postRepository;
		this.tagRepository = tagRepository;
		this.categoryRepository = categoryRepository;
		this.modelMapper = modelMapper;
		this.imageServiceImpl = imageServiceImpl;
	}

	@Override
	public PostDTO createPost(PostDTO postDTO) throws IOException {

		Post post = this.modelMapper.map(postDTO, Post.class);

		User author = userRepository.findById(postDTO.getAuthorId())
				.orElseThrow(() -> new ResourceNotFoundException("Author not found!"));
		Category category = categoryRepository.findById(postDTO.getCategoryId())
				.orElseThrow(() -> new ResourceNotFoundException("Category not found!"));

		Set<Tag> tags = new HashSet<>();
		if (postDTO.getTagId() != null && !postDTO.getTagId().isEmpty()) {
			tags.addAll(tagRepository.findAllById(postDTO.getTagId()));
		}

		if (post.getImagePublicId() != null) {
			throw new RuntimeException("Image already Exists !");
		}
		Map<String, String> uploadImage = this.imageServiceImpl.uploadImage(postDTO.getImage(), "blog_post");
		String imgUrl = uploadImage.get("secure_url");
		String publicId = uploadImage.get("public_id");

		post.setImgUrl(imgUrl);
		post.setImagePublicId(publicId);
		post.setAuthor(author);
		post.setCategory(category);
		post.setStatus(PostStatus.DRAFT);
		post.setTags(tags);
		post.setCreateAt(Instant.now());
		post.setViewsCount(0L);

		Post postSaved = postRepository.save(post);

		PostDTO dtoPost = modelMapper.map(postSaved, PostDTO.class);

		dtoPost.setAuthorId(author.getUserId());
		dtoPost.setAuthorName(author.getName());
		dtoPost.setCategoryId(category.getCategoryId());
		dtoPost.setCategoryName(category.getName());
        dtoPost.setImgUrl(imgUrl);
		Set<Long> tagIds = tags.stream().map(Tag::getTagId).collect(Collectors.toSet());
		dtoPost.setTagId(tagIds);

		Set<String> tagNames = tags.stream().map(Tag::getName).collect(Collectors.toSet());
		dtoPost.setTags(tagNames);

		return dtoPost;
	}

	@Override
	public PostDTO getPostById(Long postId) {
		Post post = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));
		Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
		Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
		PostDTO dto = this.modelMapper.map(post, PostDTO.class);
		dto.setTagId(tagId);
		dto.setTags(tagName);
		return dto;
	}

	@Override
	public PaginateResponse<PostDTO> getAllPost(int page, int size) {
		PageRequest pageable = PageRequest.of(page, size, Sort.by("createAt").ascending());
		Page<Post> postPage = this.postRepository.findAll(pageable);

		List<PostDTO> content = postPage.stream().map(post -> {
			PostDTO dto = this.modelMapper.map(post, PostDTO.class);

			// Set tag IDs
			Set<Long> tagIds = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagIds);

			// Set tag names
			Set<String> tagNames = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagNames);

			// Set author & category info (optional, if not mapped automatically)
			if (post.getAuthor() != null) {
				dto.setAuthorId(post.getAuthor().getUserId());
				dto.setAuthorName(post.getAuthor().getName());
			}
			if (post.getCategory() != null) {
				dto.setCategoryId(post.getCategory().getCategoryId());
				dto.setCategoryName(post.getCategory().getName());
			}

			return dto;
		}).collect(Collectors.toList());

		PaginateResponse<PostDTO> response = new PaginateResponse<>();
		response.setContent(content);
		response.setPageNumber(postPage.getNumber());
		response.setPageSize(postPage.getSize());
		response.setTotalElements(postPage.getTotalElements());
		response.setTotalPages(postPage.getTotalPages());
		response.setLast(postPage.isLast());
		return response;
	}

	@Override
	public PaginateResponse<PostDTO> getPostByStatus(String status, int page, int size) {
		PostStatus postStatus = PostStatus.valueOf(status.toUpperCase());
		PageRequest pageable = PageRequest.of(page, size, Sort.by("createAt").ascending());
		Page<Post> postPage = this.postRepository.findByStatus(postStatus, pageable);

		List<PostDTO> content = postPage.stream().map(post -> {
			PostDTO dto = this.modelMapper.map(post, PostDTO.class);
			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);
			return dto;
		}).collect(Collectors.toList());

		PaginateResponse<PostDTO> response = new PaginateResponse<PostDTO>();

		response.setContent(content);
		response.setPageNumber(postPage.getNumber());
		response.setPageSize(postPage.getSize());
		response.setTotalElements(postPage.getTotalElements());
		response.setTotalPages(postPage.getTotalPages());
		response.setLast(postPage.isLast());

		return response;
	}

	@Override
	public PaginateResponse<PostDTO> getPostByAuthor(Long authorId, int page, int size) {

		PageRequest pageable = PageRequest.of(page, size, Sort.by("createAt").ascending());
		Page<Post> postPage = this.postRepository.findByAuthor_UserId(authorId, pageable);
		List<PostDTO> content = postPage.stream().map(post -> {
			PostDTO dto = this.modelMapper.map(postPage, PostDTO.class);
			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);
			dto.setPostId(post.getPostId());
			dto.setContent(post.getContent());
			dto.setTitle(post.getTitle());
			dto.setImgUrl(post.getImgUrl());
			dto.setStatus(String.valueOf(post.getStatus()));
			dto.setViewsCount(post.getViewsCount());
			dto.setCreateAt(post.getCreateAt());
			dto.setUpdateAt(post.getUpdateAt());

			if (post.getAuthor() != null) {
				dto.setAuthorId(post.getAuthor().getUserId());
				dto.setAuthorName(post.getAuthor().getName());
			}

			if (post.getCategory() != null) {
				dto.setCategoryId(post.getCategory().getCategoryId());
				dto.setCategoryName(post.getCategory().getName());
			}

			return dto;
		}).collect(Collectors.toList());

		PaginateResponse<PostDTO> response = new PaginateResponse<PostDTO>();

		response.setContent(content);
		response.setPageNumber(postPage.getNumber());
		response.setPageSize(postPage.getSize());
		response.setTotalElements(postPage.getTotalElements());
		response.setTotalPages(postPage.getTotalPages());
		response.setLast(postPage.isLast());

		return response;
	}

	@Override
	public PaginateResponse<PostDTO> getPostByCategory(Long categoryId, int page, int size) {
		PageRequest pageable = PageRequest.of(page, size, Sort.by("createAt").ascending());
		Page<Post> postPage = this.postRepository.findByCategory_CategoryId(categoryId, pageable);
		List<PostDTO> content = postPage.stream().map(post -> {
			PostDTO dto = this.modelMapper.map(post, PostDTO.class);
			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);

			return dto;
		}).collect(Collectors.toList());
		PaginateResponse<PostDTO> response = new PaginateResponse<>();
		response.setContent(content);
		response.setPageNumber(postPage.getNumber());
		response.setPageSize(postPage.getSize());
		response.setTotalElements(postPage.getTotalElements());
		response.setTotalPages(postPage.getTotalPages());
		response.setLast(postPage.isLast());
		return response;
	}

	@Override
	public PaginateResponse<PostDTO> searchPostByTitle(String keyword, int page, int size) {

		PageRequest pageable = PageRequest.of(page, size, Sort.by("createAt").ascending());

		Page<Post> postPage = this.postRepository.findByTitleContainingIgnoreCase(keyword, pageable);
		if (postPage.isEmpty()) {
			throw new ResourceNotFoundException("not found !");
		}

		List<PostDTO> content = postPage.stream().map((post) -> {

			PostDTO dto = this.modelMapper.map(post, PostDTO.class);

			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);
			return dto;

		}).collect(Collectors.toList());

		PaginateResponse<PostDTO> response = new PaginateResponse<>();

		response.setContent(content);
		response.setPageNumber(postPage.getNumber());
		response.setPageSize(postPage.getSize());
		response.setTotalElements(postPage.getTotalElements());
		response.setTotalPages(postPage.getTotalPages());
		response.setLast(postPage.isLast());

		return response;
	}

	@Override
	public List<PostDTO> getTopViewedPost() {
		List<Post> posts = this.postRepository.findTop5ByStatusOrderByViewsCountDesc(PostStatus.APPROVED);
		List<PostDTO> postDTO = posts.stream().map((post) -> {
			PostDTO dto = this.modelMapper.map(post, PostDTO.class);
			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);
			return dto;
		}).collect(Collectors.toList());
		return postDTO;
	}

	@Override
	public PostDTO updatePost(Long postId, PostDTO postDTO) throws IOException {
		Post posts = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		posts.setTitle(postDTO.getTitle());
		posts.setContent(postDTO.getContent());
		posts.setStatus(PostStatus.valueOf(postDTO.getStatus().toLowerCase()));
		posts.setUpdateAt(Instant.now());

		if (posts.getImagePublicId() != null) {
			this.imageServiceImpl.deleteImage(posts.getImagePublicId());
		}

		Map<String, String> uploadImage = this.imageServiceImpl.uploadImage(postDTO.getImage(), "blog_post");
		String imgUrl = uploadImage.get("secure_url");
		String publicId = uploadImage.get("public_id");
		posts.setImgUrl(imgUrl);
		posts.setImagePublicId(publicId);

		if (postDTO.getCategoryId() != null) {
			Category category = this.categoryRepository.findById(postDTO.getCategoryId())
					.orElseThrow(() -> new ResourceNotFoundException("Category not found !"));
			posts.setCategory(category);
			postDTO.setCategoryId(category.getCategoryId());
			postDTO.setCategoryName(category.getName());
		}

		if (postDTO.getTagId() != null && !postDTO.getTagId().isEmpty()) {
			Set<Tag> tags = this.tagRepository.findAllById(postDTO.getTagId()).stream().collect(Collectors.toSet());
			posts.setTags(tags);

		}

		Post postUpdated = this.postRepository.save(posts);
		PostDTO dto = this.modelMapper.map(postUpdated, PostDTO.class);

		return dto;
	}

	@Override
	public CustomApiResponse deletePost(Long postId) throws IOException {
		Post deletePost = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		if (deletePost.getImagePublicId() != null) {
			this.imageServiceImpl.deleteImage(deletePost.getImagePublicId());
			deletePost.setImgUrl(null);
			deletePost.setImagePublicId(null);

			this.postRepository.delete(deletePost);

		}
		return CustomApiResponse.builder().message("Post successfully deleted !").build();

	}

	@Override
	public void incrementViewCount(Long postId) {
		Post post = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));
		post.setViewsCount(post.getViewsCount() + 1);

	}

	@Override
	public List<PostDTO> getTop10RecentPosts() {
		List<Post> topPosts = this.postRepository.findTop10ByOrderByCreateAtDesc();
		List<PostDTO> postDTO = topPosts.stream().map((post) -> {
			PostDTO dto = this.modelMapper.map(post, PostDTO.class);

			Set<Long> tagId = post.getTags().stream().map(Tag::getTagId).collect(Collectors.toSet());
			dto.setTagId(tagId);

			Set<String> tagName = post.getTags().stream().map(Tag::getName).collect(Collectors.toSet());
			dto.setTags(tagName);

			return dto;
		}).collect(Collectors.toList());
		return postDTO;
	}

	@Override
	public CustomApiResponse approvedPost(Long postId) {

		Post post = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		post.setStatus(PostStatus.APPROVED);

		this.postRepository.save(post);

		return CustomApiResponse.builder().message("Post Approved").build();

	}

	@Override
	public CustomApiResponse rejectPost(Long postId) {

		Post post = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		post.setStatus(PostStatus.REJECTED);

		this.postRepository.save(post);

		return CustomApiResponse.builder().message("Post rejected ").build();

	}

}
