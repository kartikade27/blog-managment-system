package com.blog.service;


import java.io.IOException;
import java.util.List;


import com.blog.dto.PostDTO;
import com.blog.response.CustomApiResponse;
import com.blog.utils.PaginateResponse;

public interface PostService {

	PostDTO createPost(PostDTO postDTO) throws IOException;
	
	PostDTO getPostById(Long postId);
	
	PaginateResponse<PostDTO>getAllPost(int page , int size);
	
	PaginateResponse<PostDTO>getPostByStatus(String status , int page , int size);
	
	PaginateResponse<PostDTO>getPostByAuthor(Long authorId , int page , int size);
	
	PaginateResponse<PostDTO>getPostByCategory(Long categoryId , int page , int size);
	
	PaginateResponse<PostDTO>searchPostByTitle(String keyword , int page , int size);
	
	List<PostDTO> getTop10RecentPosts();
	
	List<PostDTO>getTopViewedPost();
	
	PostDTO updatePost(Long postId , PostDTO postDTO) throws IOException;
	
	CustomApiResponse deletePost(Long postId) throws IOException;
	
	void incrementViewCount(Long postId);
	
	CustomApiResponse approvedPost(Long postId);
	 
	CustomApiResponse rejectPost(Long postId );
}
