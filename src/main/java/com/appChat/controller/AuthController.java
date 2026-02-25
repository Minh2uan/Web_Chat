package com.appChat.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.appChat.model.LoginRequest;
import com.appChat.model.RegisterRequest;
import com.appChat.service.AuthService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller 
@RequiredArgsConstructor

//@RequiredArgsConstructor sẽ tự sinh ra một constructor chứa tất cả các trường final
//public AuthController(AuthService authService) {
//    this.authService = authService;  -> constructor cần authService -> Spring tìm bean authService đã tạo -> controller
//}

public class AuthController {
	
	private final AuthService authService;
	
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
    
	//Đăng nhập: hiển thị form
	@GetMapping("/login")
	public String loginPage(Model model) {
		model.addAttribute("loginRequest", new LoginRequest());
		return "login";
	}
	
	//Đăng nhập: submit dữ liệu từ form và loginrequest model để hứng
	@PostMapping("/login")
	public String login(
		@ModelAttribute LoginRequest request,
		HttpSession session,
		Model model
			) {
		return authService.login(request)
				.map(user -> {
					session.setAttribute("USER_LOGIN", user);
					return "redirect:/chat";
				})
				.orElseGet(()->{
					model.addAttribute("error","Sai tài khoản hoặc mật khẩu");
					return "login";
				});
	}
	
	//Đăng kí:hiển thị form
	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("registerRequest", new RegisterRequest());
		return "register";
	}
	
	//Đăng kí: submit dữ liệu từ form đăng kí và registerrequest model để hứng
	@PostMapping("/register")
	public String register(
			@ModelAttribute RegisterRequest request,
			Model model
			) {
		
		String result = authService.register(request);
		
		return switch(result) {
			case "PASSWORD_NOT_MATCH" -> {
				model.addAttribute("error", "Mật khẩu không khớp");
				yield "register";
			}
			case "USERNAME_EXISTS" -> {
				model.addAttribute("error", "Username đã tồn tại");
				yield "register";	
			}
			case "EMAIL_EXISTS" -> {
				model.addAttribute("error", "Email đã tồn tại");
				yield "register";
			}
			default -> "redirect:/login";
	};
}
	
	//Đăng xuất
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}
