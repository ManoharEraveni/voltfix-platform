package com.voltfix.entity;

public enum VehicleType {
    EV_SCOOTER("EV Scooter (Ather, Ola, TVS iQube, Chetak)"),
    EV_BIKE("EV Motorcycle (Revolt, Tork, Ultraviolette)"),
    EV_AUTO("EV Auto / E-Rickshaw"),
    EV_CAR("EV Car (Tata Nexon/Tiago EV, MG, Hyundai)");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
