package com.voltfix.entity;

public enum VehicleClass {
    SCOOTER("Scooter"),
    MOTORCYCLE("Motorcycle"),
    AUTO("Auto / E-Rickshaw"),
    CAR("Car");

    private final String displayName;

    VehicleClass(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}
