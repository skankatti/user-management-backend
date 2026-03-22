package com.shashank.user_management_system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shashank.user_management_system.dto.AuthResponse;
import com.shashank.user_management_system.dto.LoginRequest;
import com.shashank.user_management_system.dto.RegisterRequest;
import com.shashank.user_management_system.entity.User;
import com.shashank.user_management_system.repository.UserRepository;
import com.shashank.user_management_system.util.JwtUtil;

@Service
public class AuthService {

	@Autowired
	private UserRepository repository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtUtil jwtUtil;

	public String register(RegisterRequest request) {

		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setAddress(request.getAddress());
		user.setRole(request.getRole());

		repository.save(user);

		return "User registered successfully";
	}

	public AuthResponse login(LoginRequest request) {

		User user = repository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new RuntimeException("Invalid credentials");
		}

		String token = jwtUtil.generateToken(user);

		return new AuthResponse(token);
	}
}
