package com.shashank.user_management_system.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity 
public class SecurityConfig {

	@Autowired
	private JwtFilter jwtFilter;

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http
		.cors(cors -> {})
	    .csrf(csrf -> csrf.disable())
	    .authorizeHttpRequests(auth -> auth
	    	.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
	        .requestMatchers("/auth/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
	        .requestMatchers("/admin/**").hasRole("ADMIN")
	        .requestMatchers("/user/**").hasAnyRole("ADMIN", "MANAGER", "USER")
	        .anyRequest().authenticated()
	    )
	    .httpBasic(httpBasic -> httpBasic.disable())
	    .formLogin(form -> form.disable())
	    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
}