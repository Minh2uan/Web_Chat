package com.appChat.service;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.appChat.entity.User;
import com.appChat.model.LoginRequest;
import com.appChat.model.RegisterRequest;
import com.appChat.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	
	private final UserRepository userRepository;
	private final BCryptPasswordEncoder passwordEncode;
	
	//Đăng kí
	public String register(RegisterRequest request) {
		
		if(!request.getPassword().equals(request.getConfirmPassword())) {
			return "PASSWORD_NOT_MATCH";
		}
		
		if(userRepository.existsByUsername(request.getUsername())) {
			return "USERNAME_EXISTS";
		}
		
		if(userRepository.existsByEmail(request.getEmail())) {
			return "EMAIL_EXISTS";
		}
		//MAP từ model -> entity
		User user = User.builder()
				.username(request.getUsername())
				.password(passwordEncode.encode(request.getPassword()))
				.fullName(request.getFullName())
				.email(request.getEmail())
				.build();
		
		userRepository.save(user);
		return "Đăng kí thành công";
	}
	
	
	//Đăng nhập
	public Optional<User> login(LoginRequest request){
		
		Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
		
		if(userOpt.isPresent()) {
			User user = userOpt.get();
			if(passwordEncode.matches(request.getPassword(), user.getPassword())) {
				return Optional.of(user);
			}
		}
		return Optional.empty();
	}
	
}
