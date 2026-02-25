package com.appChat.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.appChat.entity.ChatRoom;
import com.appChat.entity.ChatMessage;
import com.appChat.entity.User;
import com.appChat.repository.ChatRoomRepository;
import com.appChat.repository.MessageRepository;
import com.appChat.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final UserRepository userRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    
    // --- Lấy ChatRoom theo ID ---
    public Optional<ChatRoom> getChatRoomById(Long roomId) {
        return chatRoomRepository.findById(roomId);
    }
    // Tạo hoặc lấy ChatRoom (userId nhỏ trước)
    public ChatRoom getOrCreateChatRoom(Long userId1, Long userId2) {
        System.out.println("getOrCreateChatRoom called with userId1=" + userId1 + ", userId2=" + userId2);

        if (userId1.equals(userId2)) {
            System.err.println("SenderId = ReceiverId! senderId=" + userId1 + ", receiverId=" + userId2);
            throw new RuntimeException("Không thể chat với chính mình");
        }

        // Chuẩn hóa thứ tự: userId nhỏ trước
        Long smallerId = Math.min(userId1, userId2);
        Long largerId  = Math.max(userId1, userId2);

        // Lấy user từ DB
        User userA = userRepository.findById(smallerId).orElseThrow();
        User userB = userRepository.findById(largerId).orElseThrow();

        // Tìm room 2 chiều theo thứ tự đã chuẩn hóa
        Optional<ChatRoom> existingRoom = chatRoomRepository.findByUserIds(smallerId, largerId);
        if (existingRoom.isPresent()) {
            return existingRoom.get();
        }

        // Tạo room mới
        ChatRoom newRoom = ChatRoom.builder()
                .userA(userA)
                .userB(userB)
                .build();

        return chatRoomRepository.save(newRoom);
    }
 
    
 // --- Lưu tin nhắn vào DB ---
    public ChatMessage saveMessage(ChatRoom chatRoom, Long senderId, String content, String type, String filePath) {
        ChatMessage msg = ChatMessage.builder()
                .chatRoom(chatRoom)
                .senderId(senderId)
                .content(content)
                .type(type)
                .filePath(filePath)
                .build();
        return messageRepository.save(msg);
    }
    
    //Lấy lịch sử theo chat room
    public java.util.List<ChatMessage> getChatHistory(ChatRoom chatRoom) {
        return messageRepository.findByChatRoomOrderByCreatedAtAsc(chatRoom);
    }

}
