package com.appChat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessage {
    private Long chatRoomId;   // phòng chat
    private Long senderId;     
    private Long receiverId;   // ai nhận
    private String senderName;
    private String type;       // TEXT, IMAGE, FILE
    private String content;    
    private String filePath;   
    private Long timestamp;
}
