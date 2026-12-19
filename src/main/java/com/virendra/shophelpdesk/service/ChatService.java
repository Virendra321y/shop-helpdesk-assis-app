package com.virendra.shophelpdesk.service;

import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.dto.ComplaintClassification;

// Defines the AI operations used by the controller.
public interface ChatService {

    // Answers a message and returns the conversation ID used for this exchange.
    ChatResponse getChatResponse(String message, String conversationId);

    // Classifies a complaint into the fields in ComplaintClassification.
    ComplaintClassification classifyComplaint(String complaint);
}
