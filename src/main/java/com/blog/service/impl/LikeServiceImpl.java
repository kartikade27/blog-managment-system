package com.blog.service.impl;

import org.springframework.stereotype.Service;

import com.blog.dto.LikeDTO;
import com.blog.exception.ResourceAlreadyExists;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Like;
import com.blog.models.Post;
import com.blog.models.User;
import com.blog.repository.LikeRepository;
import com.blog.repository.PostRepository;
import com.blog.repository.UserRepository;
import com.blog.service.LikeService;

import jakarta.transaction.Transactional;

@Service
public class LikeServiceImpl implements LikeService {

	private PostRepository postRepository;

	private UserRepository userRepository;

	private LikeRepository likeRepository;

	public LikeServiceImpl(PostRepository postRepository, UserRepository userRepository,
			LikeRepository likeRepository) {
		super();
		this.postRepository = postRepository;
		this.userRepository = userRepository;
		this.likeRepository = likeRepository;
	}

	@Override
	@Transactional
	public void likePost(Long postId, Long userId) {

		Post post = this.postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		User user = this.userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Post not found !"));

		if (this.likeRepository.existsByPost_PostIdAndUser_UserId(postId, userId)) {
			throw new ResourceAlreadyExists("You Already Liked !");
		}

		Like like = Like.builder().user(user).post(post).build();
		this.likeRepository.save(like);
		LikeDTO.builder().userId(user.getUserId()).postId(post.getPostId()).build();

	}

	@Override
	public void unLikePost(Long postId, Long userId) {

		Like like = this.likeRepository.findByPost_PostIdAndUser_UserId(postId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Like not found !"));

		this.likeRepository.delete(like);
	}

	@Override
	public long getCountLike(Long postId) {

		return this.likeRepository.countByPost_PostId(postId);
	}

	@Override
	public boolean userHasLikedThisPost(Long postId, Long userId) {

		return this.likeRepository.findByPost_PostIdAndUser_UserId(postId, userId).isPresent();
	}

}
