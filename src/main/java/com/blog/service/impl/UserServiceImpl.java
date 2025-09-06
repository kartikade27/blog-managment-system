package com.blog.service.impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.blog.config.CustomUserDetail;
import com.blog.config.jwt.JwtService;
import com.blog.dto.AuthRequest;
import com.blog.dto.UserDTO;
import com.blog.exception.ResourceAlreadyExists;
import com.blog.exception.ResourceNotFoundException;
import com.blog.models.User;
import com.blog.repository.UserRepository;
import com.blog.response.CustomApiResponse;
import com.blog.response.JwtResponse;
import com.blog.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final ModelMapper modelMapper;

	private final JwtService jwtService;

	private final PasswordEncoder passwordEncoder;

	private final AuthenticationManager authenticationManager;

	public UserServiceImpl(UserRepository userRepository, ModelMapper modelMapper, JwtService jwtService,
			PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
		super();
		this.userRepository = userRepository;
		this.modelMapper = modelMapper;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
	}

	@Override
	public JwtResponse registerUser(UserDTO userDTO) {
		User user = this.modelMapper.map(userDTO, User.class);

		if (this.userRepository.existsByEmail(userDTO.getEmail())) {
			throw new ResourceAlreadyExists("User Already Exists !");
		}

		user.setPassword(this.passwordEncoder.encode(user.getPassword()));
		this.userRepository.save(user);

		CustomUserDetail customUserDetail = new CustomUserDetail(user);
		String token = this.jwtService.generateToken(customUserDetail);
		String refreshToken = this.jwtService.refreshToken(customUserDetail);

		return JwtResponse.builder().accessToken(token).refreshToken(refreshToken).build();
	}

	@Override
	public JwtResponse loginUser(AuthRequest authRequest) {
		try {
			this.authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));
		} catch (Exception e) {
			throw new BadCredentialsException("Invalid username or password ");
		}

		User user = this.userRepository.findByEmail(authRequest.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("User not found !"));
		CustomUserDetail customUserDetail = new CustomUserDetail(user);
		String token = this.jwtService.generateToken(customUserDetail);
		String refreshToken = this.jwtService.refreshToken(customUserDetail);

		return JwtResponse.builder().accessToken(token).refreshToken(refreshToken).build();
	}

	@Override
	public JwtResponse refreshToken(String refreshToken) {
		User user = this.userRepository.findByEmail(refreshToken)
				.orElseThrow(() -> new ResourceNotFoundException("Invalid refresh token !"));
		CustomUserDetail customUserDetail = new CustomUserDetail(user);
		String token = this.jwtService.generateToken(customUserDetail);
		String newRerfreshToken = this.jwtService.refreshToken(customUserDetail);
		return JwtResponse.builder().accessToken(token).refreshToken(newRerfreshToken).build();
	}

	@Override
	public boolean isValidateToken(String token) {

		return this.jwtService.validateToken(token);
	}

	@Override
	public UserDTO getUserById(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found!"));

		return modelMapper.map(user, UserDTO.class);
	}

	@Override
	public UserDTO updateUser(Long userId, UserDTO userDTO) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found!"));

		// Update only the necessary fields
		user.setName(userDTO.getName());
		user.setEmail(userDTO.getEmail());

		if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
			user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
		}

		User updatedUser = userRepository.save(user);
		return modelMapper.map(updatedUser, UserDTO.class);
	}

	@Override
	public List<UserDTO> getAllUser() {
		List<User> users = userRepository.findAll();
		return users.stream().map(user -> modelMapper.map(user, UserDTO.class)).toList();
	}

	@Override
	public CustomApiResponse deleteUser(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found!"));
		userRepository.delete(user);
		return CustomApiResponse.builder().message("User Successfully deleted....").build();
	}

	@Override
	public List<UserDTO> searchUserByName(String username) {
		List<User> search = userRepository.findByNameContainingIgnoreCase(username);
		return search.stream().map(user -> modelMapper.map(user, UserDTO.class)).toList();
	}

}
