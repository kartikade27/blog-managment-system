package com.blog.config;

import org.springframework.stereotype.Component;

import com.blog.repository.PostRepository;

@Component
public class PostSecurity {

	private final PostRepository postRepository;

	public PostSecurity(PostRepository postRepository) {
		super();
		this.postRepository = postRepository;
	}

	public boolean isPostOwner(Long postId, Long userId) {
		Boolean isPostOwner = this.postRepository.findById(postId)
				.map((post) -> post.getAuthor().getUserId().equals(userId)).orElse(false);
		return isPostOwner;
	}
}
