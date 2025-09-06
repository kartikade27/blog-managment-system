package com.blog.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.blog.dto.FollowDTO;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.Follow;
import com.blog.models.User;
import com.blog.repository.FollowRepository;
import com.blog.repository.UserRepository;
import com.blog.service.FollowService;

@Service
public class FollowServiceImpl implements FollowService {

	private UserRepository userRepository;

	private FollowRepository followRepository;

	public FollowServiceImpl(UserRepository userRepository, FollowRepository followRepository) {
		super();
		this.userRepository = userRepository;
		this.followRepository = followRepository;
	}

	@Override
	public void followUser(Long followerId, Long followingId) {

		if (followerId.equals(followingId)) {
			throw new IllegalArgumentException("You cannot follow yourself!");
		}

		if (followRepository.existsByFollower_UserIdAndFollowing_UserId(followerId, followingId)) {
			throw new IllegalStateException("Already following this user");
		}

		User follower = userRepository.findById(followerId)
				.orElseThrow(() -> new ResourceNotFoundException("Follower not found"));

		User following = userRepository.findById(followingId)
				.orElseThrow(() -> new ResourceNotFoundException("Following user not found"));

		Follow follow = Follow.builder().follower(follower).following(following).build();

		followRepository.save(follow);

	}

	@Override
	public void unfollowUser(Long followerId, Long followingId) {

		Follow follow = followRepository.findByFollower_UserIdAndFollowing_UserId(followerId, followingId)
				.orElseThrow(() -> new ResourceNotFoundException("Follow relationship not found"));
		followRepository.delete(follow);
	}

	@Override
	public List<FollowDTO> getFollowers(Long userId) {

		List<Follow> followers = followRepository.findByFollowing_UserId(userId);
		return followers.stream().map(follower -> {

			FollowDTO followDTO = FollowDTO.builder().followerId(follower.getFollower().getUserId())
					.followerName(follower.getFollower().getName()).followingId(follower.getFollowing().getUserId())
					.followingName(follower.getFollowing().getName()).build();
			return followDTO;
		}).collect(Collectors.toList());

	}

	@Override
	public List<FollowDTO> getFollowing(Long userId) {
		List<Follow> followers = followRepository.findByFollower_UserId(userId);
		return followers.stream().map(follower -> {

			FollowDTO followDTO = FollowDTO.builder().followerId(follower.getFollower().getUserId())
					.followerName(follower.getFollower().getName()).followingId(follower.getFollowing().getUserId())
					.followingName(follower.getFollowing().getName()).build();
			return followDTO;
		}).collect(Collectors.toList());
	}

	@Override
	public long getFollowerCount(Long userId) {
	  return followRepository.countByFollowing_UserId(userId);
	}

	@Override
	public long getFollowingCount(Long userId) {
		return followRepository.countByFollower_UserId(userId);
	}

}
