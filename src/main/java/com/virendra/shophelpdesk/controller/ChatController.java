package com.virendra.shophelpdesk.controller;

import com.virendra.shophelpdesk.dto.ChatRequest;
import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat")
@Validated
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {

        String answer = chatService.getChatResponse(
                request.getMessage()
        );

        ChatResponse response = new ChatResponse(answer);

        return ResponseEntity.ok(response);
    }
}
