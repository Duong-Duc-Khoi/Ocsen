package com.example.SouvenirAPI.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatDTO {
    private String senderId;
    private String receiverId;
    private String senderName;
    private String content;
    private long timestamp;
}
