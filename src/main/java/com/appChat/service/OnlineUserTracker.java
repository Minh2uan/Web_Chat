/*
 Quản lý trạng thái online/offline của user
 Dùng cho WebSocket realtime (KHÔNG phải security)
 */

package com.appChat.service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class OnlineUserTracker {

    // userId -> sessionId : user nào đang onl với session nào
    private final Map<Long, String> userSessionMap = new ConcurrentHashMap<>();

    // sessionId -> userId (để remove nhanh)
    private final Map<String, Long> sessionUserMap = new ConcurrentHashMap<>();

    //đánh dấu online
    public void setOnline(Long userId, String sessionId) {
        userSessionMap.put(userId, sessionId);
        sessionUserMap.put(sessionId, userId);
    }

    //offline
    public Long removeBySession(String sessionId) {
        Long userId = sessionUserMap.remove(sessionId);
        if (userId != null) {
            userSessionMap.remove(userId);
        }
        return userId;
    }

    //kiểm tra
    public boolean isOnline(Long userId) {
        return userSessionMap.containsKey(userId);
    }

    public Set<Long> getOnlineUsers() {
        return userSessionMap.keySet();
    }
}
