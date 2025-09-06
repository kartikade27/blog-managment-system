package com.blog.utils;

import java.util.Optional;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.blog.enums.Role;
import com.blog.models.User;
import com.blog.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

	private UserRepository userRepository;

	private PasswordEncoder passwordEncoder;

	public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		super();
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) throws Exception {
		Optional<User> admin = this.userRepository.findByEmail("kartikade27@gmail.com");

		if (admin.isEmpty()) {
			User adminUser = User.builder().name("Kartik ade").email("kartikade27@gmail.com")
					.password(this.passwordEncoder.encode("kartik@123")).role(Role.ADMIN).build();
			this.userRepository.save(adminUser);
		}
	}

}
