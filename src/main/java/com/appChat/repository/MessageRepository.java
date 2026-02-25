package com.appChat.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.appChat.entity.ChatMessage;
import com.appChat.entity.ChatRoom;

public interface MessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByChatRoomOrderByCreatedAtAsc(ChatRoom chatRoom);
}
