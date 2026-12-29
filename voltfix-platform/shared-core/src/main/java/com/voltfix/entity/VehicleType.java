package com.voltfix.entity;

public enum VehicleType {
    EV_SCOOTER(VehiclePowerType.EV, VehicleClass.SCOOTER, "EV Scooter (Ather, Ola, TVS iQube, Chetak)"),
    EV_BIKE(VehiclePowerType.EV, VehicleClass.MOTORCYCLE, "EV Motorcycle (Revolt, Tork, Ultraviolette)"),
    EV_AUTO(VehiclePowerType.EV, VehicleClass.AUTO, "EV Auto / E-Rickshaw"),
    EV_CAR(VehiclePowerType.EV, VehicleClass.CAR, "EV Car (Tata Nexon/Tiago EV, MG, Hyundai)"),
    PETROL_SCOOTER(VehiclePowerType.PETROL, VehicleClass.SCOOTER, "Petrol Scooter"),
    PETROL_MOTORCYCLE(VehiclePowerType.PETROL, VehicleClass.MOTORCYCLE, "Petrol Motorcycle"),
    PETROL_AUTO(VehiclePowerType.PETROL, VehicleClass.AUTO, "Petrol Auto"),
    PETROL_CAR(VehiclePowerType.PETROL, VehicleClass.CAR, "Petrol Car"),
    DIESEL_SCOOTER(VehiclePowerType.DIESEL, VehicleClass.SCOOTER, "Diesel Scooter"),
    DIESEL_MOTORCYCLE(VehiclePowerType.DIESEL, VehicleClass.MOTORCYCLE, "Diesel Motorcycle"),
    DIESEL_AUTO(VehiclePowerType.DIESEL, VehicleClass.AUTO, "Diesel Auto"),
    DIESEL_CAR(VehiclePowerType.DIESEL, VehicleClass.CAR, "Diesel Car"),
    CNG_SCOOTER(VehiclePowerType.CNG, VehicleClass.SCOOTER, "CNG Scooter"),
    CNG_MOTORCYCLE(VehiclePowerType.CNG, VehicleClass.MOTORCYCLE, "CNG Motorcycle"),
    CNG_AUTO(VehiclePowerType.CNG, VehicleClass.AUTO, "CNG Auto"),
    CNG_CAR(VehiclePowerType.CNG, VehicleClass.CAR, "CNG Car");

    private final VehiclePowerType powerType;
    private final VehicleClass vehicleClass;
    private final String displayName;

    VehicleType(VehiclePowerType powerType, VehicleClass vehicleClass, String displayName) {
        this.powerType = powerType;
        this.vehicleClass = vehicleClass;
        this.displayName = displayName;
    }

    public VehiclePowerType getPowerType() { return powerType; }
    public VehicleClass getVehicleClass() { return vehicleClass; }

    public static VehicleType of(VehiclePowerType powerType, VehicleClass vehicleClass) {
        return java.util.Arrays.stream(values())
                .filter(v -> v.powerType == powerType && v.vehicleClass == vehicleClass)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unsupported vehicle combination"));
    }

    public String getDisplayName() {
        return displayName;
    }
}
