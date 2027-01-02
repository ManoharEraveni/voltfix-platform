package com.voltfix.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hub_service_offerings",
        uniqueConstraints = @UniqueConstraint(name = "uk_hub_service", columnNames = {"branch_id", "service_id"}))
public class HubServiceOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private RepairService service;

    /** Optional per-hub override price. When null, the global service basePrice applies. */
    @Column(name = "custom_price", precision = 10, scale = 2)
    private BigDecimal customPrice;

    @Column(nullable = false)
    private boolean available = true;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public HubServiceOffering() {
    }

    public HubServiceOffering(Branch branch, RepairService service, BigDecimal customPrice, boolean available) {
        this.branch = branch;
        this.service = service;
        this.customPrice = customPrice;
        this.available = available;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getEffectivePrice() {
        return (customPrice != null) ? customPrice : service.getBasePrice();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public RepairService getService() { return service; }
    public void setService(RepairService service) { this.service = service; }

    public BigDecimal getCustomPrice() { return customPrice; }
    public void setCustomPrice(BigDecimal customPrice) { this.customPrice = customPrice; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
