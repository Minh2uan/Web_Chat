/*
 -Xử lý khi người dùng đăng nhập xong và mở trang chat
 -Kiểm tra user đã login hay chưa
 -Chuẩn bị dữ liệu user + trạng thái để lên trang
 -Trả về chat.jsp
 */


package com.appChat.controller;

import com.appChat.entity.User;
import com.appChat.service.UserService;
import com.appChat.service.OnlineUserTracker;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final UserService userService; 
    private final OnlineUserTracker onlineUserTracker; // theo dõi user nào đang onl/off

    @GetMapping("/chat")
    public String chatPage(Model model, HttpSession session) {
        
    	// Lấy user login từ session
        User loginUser = (User) session.getAttribute("USER_LOGIN");
        if (loginUser == null) {
            return "redirect:/login";
        }

        // Load tất cả user khác
        List<User> users = userService.getAllUsersExcept(loginUser.getUserId());

        // Map(key,value) trạng thái online
        // user.stream().map(u->{...}: duyệt danh sách user (từ db)
        List<Map<String, Object>> userListWithStatus = users.stream().map(u -> {
            //tạo 1 map mới cho mỗi user: string(tên trường),object(giá trị)
        	Map<String, Object> map = new HashMap<>();
            map.put("userId", u.getUserId());
            map.put("username", u.getUsername());
            map.put("online", onlineUserTracker.isOnline(u.getUserId()));
            return map;
        }).toList(); //chuyển stream thành List<Map<String, Object>>

        model.addAttribute("userList", userListWithStatus);
        return "chat"; // chat.jsp
    }
}
