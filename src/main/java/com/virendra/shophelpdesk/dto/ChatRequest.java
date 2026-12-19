package com.virendra.shophelpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
// JSON input for POST /api/chat.
public class ChatRequest {

    // The latest message from the customer; blank messages are rejected by validation.
    @NotBlank(message = "Message cannot be empty")
    private String message;

    // Send this ID to continue an existing conversation; omit it to start a new one.
    private String conversationId;

}
