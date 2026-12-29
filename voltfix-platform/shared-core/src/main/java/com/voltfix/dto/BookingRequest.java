package com.voltfix.dto;

import com.voltfix.entity.ServiceMode;
import com.voltfix.entity.UrgencyLevel;
import com.voltfix.entity.VehicleType;
import com.voltfix.entity.VehiclePowerType;
import com.voltfix.entity.VehicleClass;
import jakarta.validation.constraints.*;
import jakarta.validation.constraints.FutureOrPresent;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingRequest {

    @NotBlank(message = "Customer name is required")
    @Size(max = 100)
    private String customerName;

    @NotBlank(message = "10-digit mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String customerPhone;

    @Email(message = "Enter a valid email address")
    private String customerEmail;

    @NotNull(message = "Please select your power type and vehicle class")
    private VehicleType vehicleType = VehicleType.EV_SCOOTER;
    private VehiclePowerType powerType = VehiclePowerType.EV;
    private VehicleClass vehicleClass = VehicleClass.SCOOTER;

    @NotBlank(message = "Enter EV brand and model (e.g. Ather 450X, Ola S1 Pro)")
    @Size(max = 120)
    private String vehicleBrandModel;

    @Size(max = 30)
    private String registrationNumber;

    @NotNull
    private ServiceMode serviceMode = ServiceMode.DOORSTEP;

    @NotNull
    private UrgencyLevel urgencyLevel = UrgencyLevel.STANDARD;

    private Long branchId;

    @NotBlank(message = "Select your Hyderabad locality")
    private String areaName;

    @NotBlank(message = "Enter complete address / flat / street")
    @Size(max = 255)
    private String addressLine;

    @Size(max = 150)
    private String landmark;

    private Double latitude;
    private Double longitude;

    @NotNull(message = "Select preferred service date")
    @FutureOrPresent(message = "Preferred service date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate preferredDate = LocalDate.now();

    @NotBlank(message = "Select preferred time slot")
    private String preferredSlot = "10:00 AM - 12:00 PM";

    @Size(max = 600)
    private String issueNotes;

    @NotEmpty(message = "Select at least one repair service")
    private List<Long> serviceIds = new ArrayList<>();

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
        if (vehicleType != null) {
            this.powerType = vehicleType.getPowerType();
            this.vehicleClass = vehicleType.getVehicleClass();
        }
    }
    public VehiclePowerType getPowerType() { return powerType; }
    public void setPowerType(VehiclePowerType powerType) {
        this.powerType = powerType;
        updateVehicleType();
    }
    public VehicleClass getVehicleClass() { return vehicleClass; }
    public void setVehicleClass(VehicleClass vehicleClass) {
        this.vehicleClass = vehicleClass;
        updateVehicleType();
    }
    private void updateVehicleType() {
        if (powerType != null && vehicleClass != null) vehicleType = VehicleType.of(powerType, vehicleClass);
    }

    public String getVehicleBrandModel() { return vehicleBrandModel; }
    public void setVehicleBrandModel(String vehicleBrandModel) { this.vehicleBrandModel = vehicleBrandModel; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }

    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }

    public String getLandmark() { return landmark; }
    public void setLandmark(String landmark) { this.landmark = landmark; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public LocalDate getPreferredDate() { return preferredDate; }
    public void setPreferredDate(LocalDate preferredDate) { this.preferredDate = preferredDate; }

    public String getPreferredSlot() { return preferredSlot; }
    public void setPreferredSlot(String preferredSlot) { this.preferredSlot = preferredSlot; }

    public String getIssueNotes() { return issueNotes; }
    public void setIssueNotes(String issueNotes) { this.issueNotes = issueNotes; }

    public List<Long> getServiceIds() { return serviceIds; }
    public void setServiceIds(List<Long> serviceIds) { this.serviceIds = serviceIds; }
}
