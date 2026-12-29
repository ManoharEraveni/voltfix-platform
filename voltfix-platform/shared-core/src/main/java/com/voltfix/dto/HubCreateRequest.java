package com.voltfix.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.voltfix.entity.VehicleType;
import java.util.LinkedHashSet;
import java.util.Set;

public class HubCreateRequest {

    @NotBlank(message = "Hub code is required")
    private String code;

    @NotBlank(message = "Hub name is required")
    private String name;

    @NotBlank(message = "Area / locality is required")
    private String area;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Pincode is required")
    private String pincode;

    @NotBlank(message = "Phone is required")
    private String phone;

    @NotBlank(message = "WhatsApp number is required")
    private String whatsappNumber;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotBlank(message = "Open hours required")
    private String openHours = "8:00 AM - 9:00 PM";

    // Dedicated login credentials for this Hub
    @NotBlank(message = "Hub manager name is required")
    private String managerName;

    @NotBlank(message = "Hub login email is required")
    @Email(message = "Enter a valid email")
    private String managerEmail;

    @NotBlank(message = "Hub login password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String managerPassword;

    @NotEmpty(message = "Select at least one vehicle type this hub can service")
    private Set<VehicleType> supportedVehicleTypes = new LinkedHashSet<>();

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getWhatsappNumber() { return whatsappNumber; }
    public void setWhatsappNumber(String whatsappNumber) { this.whatsappNumber = whatsappNumber; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getOpenHours() { return openHours; }
    public void setOpenHours(String openHours) { this.openHours = openHours; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getManagerEmail() { return managerEmail; }
    public void setManagerEmail(String managerEmail) { this.managerEmail = managerEmail; }

    public String getManagerPassword() { return managerPassword; }
    public void setManagerPassword(String managerPassword) { this.managerPassword = managerPassword; }
    public Set<VehicleType> getSupportedVehicleTypes() { return supportedVehicleTypes; }
    public void setSupportedVehicleTypes(Set<VehicleType> supportedVehicleTypes) {
        this.supportedVehicleTypes = supportedVehicleTypes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(supportedVehicleTypes);
    }
}
