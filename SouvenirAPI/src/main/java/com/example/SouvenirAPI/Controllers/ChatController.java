package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.ChatDTO;
import com.example.SouvenirAPI.Models.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat")
    public void processMessage(@Payload ChatDTO chatMessage) {
        System.out.println("📥 Message received from: " + chatMessage.getSenderId()
                + " → " + chatMessage.getReceiverId()
                + ": " + chatMessage.getContent());
        messagingTemplate.convertAndSend("/topic/chat/" + chatMessage.getReceiverId(), chatMessage);
    }
}
