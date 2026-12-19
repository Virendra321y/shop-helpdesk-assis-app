package com.virendra.shophelpdesk.dto;

public record ComplaintClassification(
        Category category,
        Priority priority,
        String summary
) {
    public enum Category {
        ORDER,
        DELIVERY,
        RETURN,
        PAYMENT,
        PRODUCT,
        OTHER
    }

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }
}
