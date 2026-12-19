package com.virendra.shophelpdesk.service;

import com.virendra.shophelpdesk.dto.ChatResponse;
import com.virendra.shophelpdesk.dto.ComplaintClassification;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
// Contains the prompt, model calls, and simple in-memory conversation history.
public class ChatServiceImpl implements ChatService {

    // Keep only the latest exchanges so the prompt does not grow forever.
    private static final int MAX_EXCHANGES = 10;

    // The system instruction describes how the assistant should behave on every chat request.
    private static final String HELP_DESK_INSTRUCTION = """
            You are a shop helpdesk assistant. Answer customers politely and in simple language.
            Use only information provided in the conversation. If you do not have enough
            information, say so clearly and ask a useful follow-up question. Do not invent
            order status, shop policies, or other facts.
            """;

    // The system instruction describes the fields expected for complaint classification.
    private static final String CLASSIFICATION_INSTRUCTION = """
            Classify the customer's shop complaint. Return only one valid JSON object with
            exactly these fields: category, priority, summary.
            category must be one of ORDER, DELIVERY, RETURN, PAYMENT, PRODUCT, OTHER.
            priority must be one of LOW, MEDIUM, HIGH.
            summary must be a concise, non-empty string of at most 500 characters.
            Do not include markdown or any text outside the JSON object.
            """;

    private ChatClient chatClient;
    // Stores conversation history only while this application process is running.
    private final ConcurrentHashMap<String, List<String>> conversations = new ConcurrentHashMap<>();

    // Spring injects its configured builder and this method creates the client used for model calls.
    @Autowired
    public void setChatClientBuilder(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public ChatResponse getChatResponse(String message, String requestedConversationId) {
        // Reuse the supplied ID, or create one for the first message in a new conversation.
        String conversationId = requestedConversationId == null || requestedConversationId.isBlank()
                ? UUID.randomUUID().toString()
                : requestedConversationId;
        List<String> history = conversations.computeIfAbsent(conversationId, ignored -> new ArrayList<>());

        // Only serialize requests for this conversation so its messages stay in order.
        synchronized (history) {
            StringBuilder prompt = new StringBuilder();
            for (String exchange : history) {
                prompt.append(exchange).append('\n');
            }
            // Add the latest message after the earlier customer/assistant exchanges.
            prompt.append("Customer: ").append(message);

            // Send behavior instructions separately from the conversation text.
            String answer = chatClient.prompt()
                    .system(HELP_DESK_INSTRUCTION)
                    .user(prompt.toString())
                    .call()
                    .content();

            // Save both sides of the exchange so the next request can use this context.
            history.add("Customer: " + message + "\nAssistant: " + answer);
            if (history.size() > MAX_EXCHANGES) {
                history.remove(0);
            }
            return new ChatResponse(answer, conversationId);
        }
    }

    @Override
    public ComplaintClassification classifyComplaint(String complaint) {
        // Ask Spring AI to convert the model response into the Java record.
        return chatClient.prompt()
                .system(CLASSIFICATION_INSTRUCTION)
                .user(complaint)
                .call()
                .entity(ComplaintClassification.class);
    }
}
