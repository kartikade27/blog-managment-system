package com.blog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blog.models.Follow;

public interface FollowRepository extends JpaRepository<Follow, Long> {

	List<Follow> findByFollower_UserId(Long followerId);

	List<Follow> findByFollowing_UserId(Long followingId);

	boolean existsByFollower_UserIdAndFollowing_UserId(Long followerId, Long followingId);

	long countByFollower_UserId(Long followerId);

	long countByFollowing_UserId(Long followingId);

	Optional<Follow> findByFollower_UserIdAndFollowing_UserId(Long followerId, Long followingId);
}
