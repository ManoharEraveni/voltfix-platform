package com.voltfix.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(length = 120)
    private String specialization;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "petrol_bunk_id")
    private PetrolBunk petrolBunk;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "mechanic_location_latitude")
    private Double mechanicLocationLatitude;

    @Column(name = "mechanic_location_longitude")
    private Double mechanicLocationLongitude;

    @Column(name = "mechanic_location_updated_at")
    private LocalDateTime mechanicLocationUpdatedAt;

    public UserAccount() {
    }

    public UserAccount(String fullName, String email, String phone, String passwordHash,
                       Role role, String specialization, Branch branch) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.specialization = specialization;
        this.branch = branch;
        this.available = true;
        this.active = true;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public PetrolBunk getPetrolBunk() { return petrolBunk; }
    public void setPetrolBunk(PetrolBunk petrolBunk) { this.petrolBunk = petrolBunk; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public Double getMechanicLocationLatitude() { return mechanicLocationLatitude; }
    public Double getMechanicLocationLongitude() { return mechanicLocationLongitude; }
    public LocalDateTime getMechanicLocationUpdatedAt() { return mechanicLocationUpdatedAt; }
    public void setMechanicLocation(Double latitude, Double longitude, LocalDateTime updatedAt) {
        this.mechanicLocationLatitude = latitude;
        this.mechanicLocationLongitude = longitude;
        this.mechanicLocationUpdatedAt = updatedAt;
    }
}
