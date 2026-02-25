/*
 - Nhận thông tin client khi user online
 - Gắn userId ↔ WebSocket sessionId
 - Broadcast danh sách user online
 */

package com.appChat.controller;

import java.util.Map;
import java.util.Set;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import com.appChat.service.OnlineUserTracker;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatStatusController {

    private final SimpMessagingTemplate messagingTemplate;
    private final OnlineUserTracker onlineUserTracker;

  
    @MessageMapping("/status.online") 
    public void setOnline(
            Map<String, Object> payload,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        Long userId = Long.valueOf(payload.get("userId").toString());

        //Lấy sessionId
        String sessionId = headerAccessor.getSessionId();

        // gắn userId <-> sessionId
        onlineUserTracker.setOnline(userId, sessionId);

        broadcastStatus();
    }

    // Broadcast danh sách user online
    private void broadcastStatus() {
        Set<Long> onlineUsers = onlineUserTracker.getOnlineUsers();
        messagingTemplate.convertAndSend("/topic/status", onlineUsers);
    }
    
    @MessageMapping("/status.offline")
    public void setOffline(
            Map<String, Object> payload,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        String sessionId = headerAccessor.getSessionId();
        onlineUserTracker.removeBySession(sessionId);
        broadcastStatus();
    }
}
