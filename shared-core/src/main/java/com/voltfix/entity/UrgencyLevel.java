package com.voltfix.entity;

public enum UrgencyLevel {
    STANDARD("Standard Slot"),
    EXPRESS("Express 90-Min Priority");

    private final String displayName;

    UrgencyLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
