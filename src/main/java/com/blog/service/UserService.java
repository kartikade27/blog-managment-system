package com.blog.service;

import java.util.List;

import com.blog.dto.AuthRequest;
import com.blog.dto.UserDTO;
import com.blog.response.CustomApiResponse;
import com.blog.response.JwtResponse;

public interface UserService {

	JwtResponse registerUser(UserDTO userDTO);
	
	JwtResponse loginUser(AuthRequest authRequest);
	
	JwtResponse refreshToken(String refreshToken);
	
	boolean isValidateToken(String token);
	
	UserDTO getUserById(Long userId);
	
	UserDTO updateUser(Long userId , UserDTO userDTO);
	
	List<UserDTO>getAllUser();
	
	CustomApiResponse deleteUser(Long userId);
	
	List<UserDTO>searchUserByName(String username);
	
	 
}
