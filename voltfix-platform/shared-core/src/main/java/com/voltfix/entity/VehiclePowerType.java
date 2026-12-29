package com.voltfix.entity;

public enum VehiclePowerType {
    EV("Electric"),
    PETROL("Petrol"),
    DIESEL("Diesel"),
    CNG("CNG");

    private final String displayName;

    VehiclePowerType(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
