package com.voltfix.user.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_accounts", uniqueConstraints = @UniqueConstraint(name = "uk_customer_account_contact", columnNames = "contact"))
public class CustomerAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 160)
    private String contact;

    @Column(name = "contact_type", nullable = false, length = 10)
    private String contactType;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected CustomerAccount() {}

    public CustomerAccount(String fullName, String contact, String contactType, String passwordHash) {
        this.fullName = fullName;
        this.contact = contact;
        this.contactType = contactType;
        this.passwordHash = passwordHash;
    }

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getContact() { return contact; }
    public String getContactType() { return contactType; }
    public String getPasswordHash() { return passwordHash; }
}
