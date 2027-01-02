package com.voltfix.entity;

public enum ServiceMode {
    DOORSTEP("Doorstep Mechanic Visit"),
    BRANCH("Branch Workshop Drop-in");

    private final String displayName;

    ServiceMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
