package com.voltfix.entity;

public enum BookingStatus {
    PENDING("Booking Received", "warning"),
    CONFIRMED("Branch Confirmed", "info"),
    MECHANIC_ASSIGNED("Mechanic Assigned", "info"),
    EN_ROUTE("Mechanic On The Way", "primary"),
    IN_PROGRESS("Repair In Progress", "primary"),
    COMPLETED("Completed", "success"),
    CANCELLED("Cancelled", "danger");

    private final String displayName;
    private final String badgeType;

    BookingStatus(String displayName, String badgeType) {
        this.displayName = displayName;
        this.badgeType = badgeType;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeType() {
        return badgeType;
    }

    public int getStepOrder() {
        return switch (this) {
            case PENDING -> 1;
            case CONFIRMED -> 2;
            case MECHANIC_ASSIGNED -> 3;
            case EN_ROUTE -> 4;
            case IN_PROGRESS -> 5;
            case COMPLETED -> 6;
            case CANCELLED -> 0;
        };
    }
}
