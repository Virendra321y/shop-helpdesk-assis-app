package com.virendra.shophelpdesk.controller;

import com.virendra.shophelpdesk.dto.ChatRequest;
import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.dto.ComplaintClassification;
import com.virendra.shophelpdesk.dto.ComplaintRequest;
import com.virendra.shophelpdesk.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chat")
@Validated
// Receives HTTP requests and delegates the actual AI work to the service.
public class ChatController {

    private final ChatService chatService;

    // Spring provides the service here so the controller does not build AI requests itself.
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Accepts a customer message and returns the model answer with its conversation ID.
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(
                chatService.getChatResponse(request.getMessage(), request.getConversationId()));
    }

    // Sends a complaint for classification and returns its category, priority, and summary.
    @PostMapping("/classify")
    public ResponseEntity<ComplaintClassification> classifyComplaint(
            @Valid @RequestBody ComplaintRequest request) {
        return ResponseEntity.ok(chatService.classifyComplaint(request.complaint()));
    }
}
