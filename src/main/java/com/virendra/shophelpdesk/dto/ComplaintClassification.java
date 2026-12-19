package com.virendra.shophelpdesk.dto;

// The Java object Spring AI asks the model response to map into.
public record ComplaintClassification(
        // These fields are returned as JSON properties.
        Category category,
        Priority priority,
        String summary
) {
    // Keep categories aligned with the options in the classification prompt.
    public enum Category {
        ORDER,
        DELIVERY,
        RETURN,
        PAYMENT,
        PRODUCT,
        OTHER
    }

    // The model chooses one of these priority levels.
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }
}
