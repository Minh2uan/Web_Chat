package com.appChat.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.appChat.entity.ChatRoom;
import com.appChat.model.ChatMessage; 

import com.appChat.service.ChatService;
import com.appChat.service.UserService;


import lombok.RequiredArgsConstructor;


@Controller
@RequiredArgsConstructor
public class ChatSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;
    private final UserService userService;
    
    @MessageMapping("/chat.send")
    
    public void send(ChatMessage message) {
    	try {
    	
    	if(message.getSenderId() == null) {
            System.err.println("[ERROR] senderId null!");
            return;
        }
    	
    	//Lấy sender
    	com.appChat.entity.User sender = userService.getById(message.getSenderId());
    	if (sender == null) return;

        //Lấy receiver
        Long receiverId = message.getReceiverId();

        //Lấy ChatRoom từ DB nếu có, nếu không tạo mới
        ChatRoom room = null;
        
        if (message.getChatRoomId() != null) {
            room = chatService.getChatRoomById(message.getChatRoomId()).orElse(null);
        }

        if (room == null) {
            if (receiverId == null || receiverId.equals(sender.getUserId())) {
                throw new RuntimeException("ReceiverId không được null hoặc trùng senderId khi tạo phòng mới");
            }
            // Tạo hoặc lấy ChatRoom giữa sender & receiver
            room = chatService.getOrCreateChatRoom(sender.getUserId(), receiverId);
        } else {
            // Nếu room tồn tại nhưng receiverId null -> dựa vào sender -> recieverId
            if (receiverId == null) {
                receiverId = room.getUserA().getUserId().equals(sender.getUserId())
                        ? room.getUserB().getUserId()
                        : room.getUserA().getUserId();
            }
        }

        //Kiểm tra receiverId cuối cùng
        if (receiverId == null || receiverId.equals(sender.getUserId())) {
            throw new RuntimeException("ReceiverId không hợp lệ");
        }

        //Lưu message vào DB
        com.appChat.entity.ChatMessage savedMessage = chatService.saveMessage(
                room,
                sender.getUserId(),
                message.getContent(),
                message.getType(),
                message.getFilePath()
        );
        System.out.println("[DEBUG] savedMessage: " + savedMessage);

        if (savedMessage == null || savedMessage.getId() == null) {
            throw new RuntimeException("Lưu message thất bại");
        }

        //Tạo model ChatMessage -> fe
        ChatMessage msgToSend = new ChatMessage();
        msgToSend.setChatRoomId(savedMessage.getChatRoom().getId());
        msgToSend.setSenderId(sender.getUserId());
        msgToSend.setReceiverId(receiverId);
        
        msgToSend.setSenderName(sender.getUsername() != null ? sender.getUsername() : "Unknown");
        msgToSend.setContent(savedMessage.getContent() != null ? savedMessage.getContent() : "(no content)");
        msgToSend.setType(savedMessage.getType());
        msgToSend.setFilePath(savedMessage.getFilePath());
        msgToSend.setTimestamp(System.currentTimeMillis());

        //Gửi message tới ng nhận và ng gửi

        messagingTemplate.convertAndSend("/queue/messages/" + receiverId, msgToSend);
        messagingTemplate.convertAndSend("/queue/messages/" + sender.getUserId(), msgToSend);



    	} catch (Exception e) {
			// TODO: handle exception
		}
    }
}
