package com.voltfix.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "booking_items")
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private RepairService service;

    @Column(name = "service_name", nullable = false, length = 120)
    private String serviceName;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "warranty_days", nullable = false)
    private int warrantyDays = 30;

    public BookingItem() {
    }

    public BookingItem(RepairService service) {
        this(service, service.getBasePrice());
    }

    public BookingItem(RepairService service, BigDecimal effectivePrice) {
        this.service = service;
        this.serviceName = service.getName();
        this.unitPrice = effectivePrice;
        this.warrantyDays = service.getWarrantyDays();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public RepairService getService() { return service; }
    public void setService(RepairService service) { this.service = service; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getWarrantyDays() { return warrantyDays; }
    public void setWarrantyDays(int warrantyDays) { this.warrantyDays = warrantyDays; }
}
