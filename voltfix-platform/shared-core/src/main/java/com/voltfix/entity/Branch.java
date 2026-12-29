package com.voltfix.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String area;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String address;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String pincode;

    @NotBlank
    @Column(nullable = false, length = 20)
    private String phone;

    @NotBlank
    @Column(name = "whatsapp_number", nullable = false, length = 20)
    private String whatsappNumber;

    @NotNull
    @Column(nullable = false)
    private Double latitude;

    @NotNull
    @Column(nullable = false)
    private Double longitude;

    @NotBlank
    @Column(name = "open_hours", nullable = false, length = 60)
    private String openHours;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "service_catalog_initialized", nullable = false, columnDefinition = "boolean default false")
    private boolean serviceCatalogInitialized = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "branch_vehicle_types", joinColumns = @JoinColumn(name = "branch_id"))
    @Column(name = "vehicle_type", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Set<VehicleType> supportedVehicleTypes = new LinkedHashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Branch() {
    }

    public Branch(String code, String name, String area, String address, String pincode,
                  String phone, String whatsappNumber, Double latitude, Double longitude,
                  String openHours, boolean active) {
        this.code = code;
        this.name = name;
        this.area = area;
        this.address = address;
        this.pincode = pincode;
        this.phone = phone;
        this.whatsappNumber = whatsappNumber;
        this.latitude = latitude;
        this.longitude = longitude;
        this.openHours = openHours;
        this.active = active;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isServiceCatalogInitialized() { return serviceCatalogInitialized; }
    public void setServiceCatalogInitialized(boolean initialized) { this.serviceCatalogInitialized = initialized; }
    public Set<VehicleType> getSupportedVehicleTypes() { return supportedVehicleTypes; }
    public void setSupportedVehicleTypes(Set<VehicleType> supportedVehicleTypes) {
        this.supportedVehicleTypes = supportedVehicleTypes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(supportedVehicleTypes);
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
