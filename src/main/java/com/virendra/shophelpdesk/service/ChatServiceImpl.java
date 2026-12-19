package com.virendra.shophelpdesk.service;

import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.dto.ComplaintClassification;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatServiceImpl implements ChatService {

    private static final int MAX_EXCHANGES = 10;

    private static final String HELP_DESK_INSTRUCTION = """
            You are a shop helpdesk assistant. Answer customers politely and in simple language.
            Use only information provided in the conversation. If you do not have enough
            information, say so clearly and ask a useful follow-up question. Do not invent
            order status, shop policies, or other facts.
            """;

    private static final String CLASSIFICATION_INSTRUCTION = """
            Classify the customer's shop complaint. Return only one valid JSON object with
            exactly these fields: category, priority, summary.
            category must be one of ORDER, DELIVERY, RETURN, PAYMENT, PRODUCT, OTHER.
            priority must be one of LOW, MEDIUM, HIGH.
            summary must be a concise, non-empty string of at most 500 characters.
            Do not include markdown or any text outside the JSON object.
            """;

    private final ChatClient chatClient;
    private final ConcurrentHashMap<String, List<String>> conversations = new ConcurrentHashMap<>();

    public ChatServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public ChatResponse getChatResponse(String message, String requestedConversationId) {
        String conversationId = requestedConversationId == null || requestedConversationId.isBlank()
                ? UUID.randomUUID().toString()
                : requestedConversationId;
        List<String> history = conversations.computeIfAbsent(conversationId, ignored -> new ArrayList<>());

        synchronized (history) {
            StringBuilder prompt = new StringBuilder();
            for (String exchange : history) {
                prompt.append(exchange).append('\n');
            }
            prompt.append("Customer: ").append(message);

            String answer = chatClient.prompt()
                    .system(HELP_DESK_INSTRUCTION)
                    .user(prompt.toString())
                    .call()
                    .content();

            history.add("Customer: " + message + "\nAssistant: " + answer);
            if (history.size() > MAX_EXCHANGES) {
                history.remove(0);
            }
            return new ChatResponse(answer, conversationId);
        }
    }

    @Override
    public ComplaintClassification classifyComplaint(String complaint) {
        return chatClient.prompt()
                .system(CLASSIFICATION_INSTRUCTION)
                .user(complaint)
                .call()
                .entity(ComplaintClassification.class);
    }
}
