package com.blog.service;

import java.util.List;

import com.blog.dto.FollowDTO;

public interface FollowService {

	void followUser(Long followerId, Long followingId);

	void unfollowUser(Long followerId, Long followingId);

	List<FollowDTO> getFollowers(Long userId);

	List<FollowDTO> getFollowing(Long userId);

	long getFollowerCount(Long userId);

	long getFollowingCount(Long userId);
}
