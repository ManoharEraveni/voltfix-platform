package com.voltfix.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "repair_services")
public class RepairService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 40)
    private ServiceCategory category;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 30)
    private VehicleType vehicleType;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Min(10)
    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Min(0)
    @Column(name = "warranty_days", nullable = false)
    private int warrantyDays = 30;

    @Column(name = "doorstep_eligible", nullable = false)
    private boolean doorstepEligible = true;

    @Column(nullable = false)
    private boolean active = true;

    public RepairService() {
    }

    public RepairService(String code, String name, String description, ServiceCategory category,
                         VehicleType vehicleType, BigDecimal basePrice, int estimatedMinutes,
                         int warrantyDays, boolean doorstepEligible) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.category = category;
        this.vehicleType = vehicleType;
        this.basePrice = basePrice;
        this.estimatedMinutes = estimatedMinutes;
        this.warrantyDays = warrantyDays;
        this.doorstepEligible = doorstepEligible;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ServiceCategory getCategory() { return category; }
    public void setCategory(ServiceCategory category) { this.category = category; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public int getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(int estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public int getWarrantyDays() { return warrantyDays; }
    public void setWarrantyDays(int warrantyDays) { this.warrantyDays = warrantyDays; }

    public boolean isDoorstepEligible() { return doorstepEligible; }
    public void setDoorstepEligible(boolean doorstepEligible) { this.doorstepEligible = doorstepEligible; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
