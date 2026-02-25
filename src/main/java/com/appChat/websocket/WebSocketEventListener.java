package com.appChat.websocket;

import com.appChat.service.OnlineUserTracker;

import lombok.RequiredArgsConstructor;


import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final OnlineUserTracker onlineUserTracker;
    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String sessionId = event.getSessionId();
        Long userId = onlineUserTracker.removeBySession(sessionId);

        if (userId != null) {
            messagingTemplate.convertAndSend("/topic/status", userId);
        }
    }
}
