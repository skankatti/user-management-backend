package com.shashank.user_management_system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shashank.user_management_system.dto.AuthResponse;
import com.shashank.user_management_system.dto.LoginRequest;
import com.shashank.user_management_system.dto.RegisterRequest;
import com.shashank.user_management_system.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private AuthService service;

	@PostMapping("/register")
	public String register(@RequestBody RegisterRequest request) {
		return service.register(request);
	}

	@PostMapping("/login")
	public AuthResponse login(@RequestBody LoginRequest request) {
		return service.login(request);
	}
}
