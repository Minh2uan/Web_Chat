package com.appChat.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.appChat.entity.User;

//interface: là nơi khai báo "có những hàm gì", còn thực thi nó thì do Spring
//<user,long>:user = entity map với table users, long kiểu của khóa chính
public interface UserRepository extends JpaRepository<User, Long> {
	
	//sử dụng optional để xử lý trường hợp không tồn tại
	//findBy <-> select * from users where username = ?
	Optional<User> findByUsername(String username);
	
	//check username tồn tại chưa
	//exist <-> select count(*) > 0 from users where username = ?
	boolean existsByUsername(String username);
	
	//check email tồn tại chưa
	boolean existsByEmail(String email);
}
