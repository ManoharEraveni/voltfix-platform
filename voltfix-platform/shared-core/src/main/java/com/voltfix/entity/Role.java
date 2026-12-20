package com.voltfix.entity;

public enum Role {
    ADMIN("Super Admin"),
    HUB_MANAGER("Hub Manager"),
    MECHANIC("Field Mechanic");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
