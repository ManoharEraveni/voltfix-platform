package com.voltfix.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true, length = 30)
    private String bookingCode;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_phone", nullable = false, length = 20)
    private String customerPhone;

    @Column(name = "customer_email", length = 120)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "vehicle_type", nullable = false, length = 30)
    private VehicleType vehicleType;

    @Column(name = "vehicle_brand_model", nullable = false, length = 120)
    private String vehicleBrandModel;

    @Column(name = "registration_number", length = 30)
    private String registrationNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_mode", nullable = false, length = 20)
    private ServiceMode serviceMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency_level", nullable = false, length = 20)
    private UrgencyLevel urgencyLevel = UrgencyLevel.STANDARD;

    @Column(name = "area_name", nullable = false, length = 100)
    private String areaName;

    @Column(name = "address_line", nullable = false, length = 255)
    private String addressLine;

    @Column(length = 150)
    private String landmark;

    private Double latitude;
    private Double longitude;

    @Column(name = "customer_tracking_latitude")
    private Double customerTrackingLatitude;

    @Column(name = "customer_tracking_longitude")
    private Double customerTrackingLongitude;

    @Column(name = "customer_tracking_updated_at")
    private LocalDateTime customerTrackingUpdatedAt;

    @Column(name = "distance_km", nullable = false, precision = 6, scale = 2)
    private BigDecimal distanceKm = BigDecimal.ZERO;

    @Column(name = "preferred_date", nullable = false)
    private LocalDate preferredDate;

    @Column(name = "preferred_slot", nullable = false, length = 40)
    private String preferredSlot;

    @Column(name = "issue_notes", length = 600)
    private String issueNotes;

    @Column(name = "service_subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal serviceSubtotal = BigDecimal.ZERO;

    @Column(name = "doorstep_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal doorstepCharge = BigDecimal.ZERO;

    @Column(name = "express_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal expressCharge = BigDecimal.ZERO;

    @Column(name = "extra_parts_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal extraPartsCharge = BigDecimal.ZERO;

    @Column(name = "gst_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal gstAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BookingStatus status = BookingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "mechanic_notes", length = 600)
    private String mechanicNotes;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_mechanic_id")
    private UserAccount assignedMechanic;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<BookingItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addItem(BookingItem item) {
        item.setBooking(this);
        this.items.add(item);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public VehicleType getVehicleType() { return vehicleType; }
    public void setVehicleType(VehicleType vehicleType) { this.vehicleType = vehicleType; }

    public String getVehicleBrandModel() { return vehicleBrandModel; }
    public void setVehicleBrandModel(String vehicleBrandModel) { this.vehicleBrandModel = vehicleBrandModel; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public UrgencyLevel getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(UrgencyLevel urgencyLevel) { this.urgencyLevel = urgencyLevel; }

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

    public Double getCustomerTrackingLatitude() { return customerTrackingLatitude; }
    public void setCustomerTrackingLatitude(Double value) { this.customerTrackingLatitude = value; }

    public Double getCustomerTrackingLongitude() { return customerTrackingLongitude; }
    public void setCustomerTrackingLongitude(Double value) { this.customerTrackingLongitude = value; }

    public LocalDateTime getCustomerTrackingUpdatedAt() { return customerTrackingUpdatedAt; }
    public void setCustomerTrackingUpdatedAt(LocalDateTime value) { this.customerTrackingUpdatedAt = value; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    public LocalDate getPreferredDate() { return preferredDate; }
    public void setPreferredDate(LocalDate preferredDate) { this.preferredDate = preferredDate; }

    public String getPreferredSlot() { return preferredSlot; }
    public void setPreferredSlot(String preferredSlot) { this.preferredSlot = preferredSlot; }

    public String getIssueNotes() { return issueNotes; }
    public void setIssueNotes(String issueNotes) { this.issueNotes = issueNotes; }

    public BigDecimal getServiceSubtotal() { return serviceSubtotal; }
    public void setServiceSubtotal(BigDecimal serviceSubtotal) { this.serviceSubtotal = serviceSubtotal; }

    public BigDecimal getDoorstepCharge() { return doorstepCharge; }
    public void setDoorstepCharge(BigDecimal doorstepCharge) { this.doorstepCharge = doorstepCharge; }

    public BigDecimal getExpressCharge() { return expressCharge; }
    public void setExpressCharge(BigDecimal expressCharge) { this.expressCharge = expressCharge; }

    public BigDecimal getExtraPartsCharge() { return extraPartsCharge; }
    public void setExtraPartsCharge(BigDecimal extraPartsCharge) { this.extraPartsCharge = extraPartsCharge; }

    public BigDecimal getGstAmount() { return gstAmount; }
    public void setGstAmount(BigDecimal gstAmount) { this.gstAmount = gstAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getMechanicNotes() { return mechanicNotes; }
    public void setMechanicNotes(String mechanicNotes) { this.mechanicNotes = mechanicNotes; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public UserAccount getAssignedMechanic() { return assignedMechanic; }
    public void setAssignedMechanic(UserAccount assignedMechanic) { this.assignedMechanic = assignedMechanic; }

    public List<BookingItem> getItems() { return items; }
    public void setItems(List<BookingItem> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
