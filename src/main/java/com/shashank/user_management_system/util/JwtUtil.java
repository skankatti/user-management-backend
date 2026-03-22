package com.shashank.user_management_system.util;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import com.shashank.user_management_system.entity.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final String SECRET = "mysecretkeymysecretkeymysecretkey123";
	private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

	public String generateToken(User user) {
		return Jwts.builder().setSubject(user.getEmail()).claim("role", user.getRole()).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + 3600000)).signWith(key).compact();
	}

	public String extractUsername(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
	}

	public boolean validateToken(String token, String username) {
		return username.equals(extractUsername(token)) && !isExpired(token);
	}

	private boolean isExpired(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getExpiration()
				.before(new Date());
	}
}
