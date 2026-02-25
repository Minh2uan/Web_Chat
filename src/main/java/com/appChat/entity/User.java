package com.appChat.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "users")
@Getter 
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id") 
	private Long userId; //khong trùng tên trong db thì phải có name
	
	@Column(nullable = false, unique = true, length = 50)
	private String username;
	
	@Column(nullable = false, length = 255)
	private String password;
	
	@Column(name = "full_name",nullable = true, length = 100)
	private String fullName;
	
	@Column(nullable = true, unique = true, length = 100)
	private String email;
	
	@Column(nullable = true, length = 255)
	private String avatar;
	
	@Column(name = "created_at", nullable = true)
	private LocalDateTime createdAt;
	
	@PrePersist //chạy trước khi insert db
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
	}
	
	
	

}
