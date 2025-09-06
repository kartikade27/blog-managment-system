package com.blog.service;

public interface LikeService {

	void likePost(Long postId , Long userId);
	
	void unLikePost(Long postId , Long userId);
	
	long getCountLike(Long postId);
	
	boolean userHasLikedThisPost(Long postId , Long userId);
	
}
