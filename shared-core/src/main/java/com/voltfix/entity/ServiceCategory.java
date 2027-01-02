package com.voltfix.entity;

public enum ServiceCategory {
    BATTERY("Battery & BMS"),
    MOTOR_CONTROLLER("Motor & Controller"),
    CHARGING("Charger & Port"),
    GENERAL_SERVICE("General Vehicle Service"),
    BRAKES_TYRES("Brakes & Tyres"),
    EMERGENCY("Emergency & Roadside");

    private final String displayName;

    ServiceCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
