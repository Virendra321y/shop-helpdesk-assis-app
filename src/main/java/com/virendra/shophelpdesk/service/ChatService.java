package com.virendra.shophelpdesk.service;

import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.dto.ComplaintClassification;

public interface ChatService {

    ChatResponse getChatResponse(String message, String conversationId);

    ComplaintClassification classifyComplaint(String complaint);
}
