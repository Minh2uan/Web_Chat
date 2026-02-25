package com.appChat.controller;

import com.appChat.entity.ChatMessage;
import com.appChat.entity.ChatRoom;
import com.appChat.entity.User;
import com.appChat.service.ChatService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatService chatService;

    @GetMapping("/chatroom")
    public Map<String,Object> getOrCreateChatRoom(@RequestParam Long userId, HttpSession session) {
        User currentUser = (User) session.getAttribute("USER_LOGIN");
        if(currentUser == null) throw new RuntimeException("Chưa login");
        
        if(userId == null) throw new RuntimeException("userId null");
        
        //Lấy hoặc tạo ChatRoom giữa current và userId
        ChatRoom room = chatService.getOrCreateChatRoom(currentUser.getUserId(), userId);
        
        //Lấy lịch sử chat của room đó nếu có
        List<ChatMessage> messages = chatService.getChatHistory(room);
        
        Map<String,Object> res = new HashMap<>();
        res.put("id", room.getId());
        res.put("messages", messages);
        return res; //Json: id : message
        
    }
}
