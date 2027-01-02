package com.voltfix.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "fuel_emergency_requests")
public class FuelEmergencyRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_code", nullable = false, unique = true, length = 40)
    private String requestCode;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_phone", nullable = false, length = 20)
    private String customerPhone;

    @Column(name = "vehicle_details", length = 120)
    private String vehicleDetails;

    @Column(name = "liters_requested", nullable = false)
    private Integer litersRequested;

    @Column(name = "area_name", nullable = false, length = 100)
    private String areaName;

    @Column(name = "address_line", nullable = false, length = 255)
    private String addressLine;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FuelEmergencyStatus status = FuelEmergencyStatus.REQUESTED;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "petrol_bunk_id", nullable = false)
    private PetrolBunk petrolBunk;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_member_id")
    private UserAccount assignedMember;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getRequestCode() { return requestCode; }
    public void setRequestCode(String requestCode) { this.requestCode = requestCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getVehicleDetails() { return vehicleDetails; }
    public void setVehicleDetails(String vehicleDetails) { this.vehicleDetails = vehicleDetails; }
    public Integer getLitersRequested() { return litersRequested; }
    public void setLitersRequested(Integer litersRequested) { this.litersRequested = litersRequested; }
    public String getAreaName() { return areaName; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public FuelEmergencyStatus getStatus() { return status; }
    public void setStatus(FuelEmergencyStatus status) { this.status = status; }
    public PetrolBunk getPetrolBunk() { return petrolBunk; }
    public void setPetrolBunk(PetrolBunk petrolBunk) { this.petrolBunk = petrolBunk; }
    public UserAccount getAssignedMember() { return assignedMember; }
    public void setAssignedMember(UserAccount assignedMember) { this.assignedMember = assignedMember; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
