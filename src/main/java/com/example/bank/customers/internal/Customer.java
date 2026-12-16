package com.example.bank.customers.internal;

import com.example.bank.customers.api.VerificationResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Internal to Customers. Other modules see a VerificationResult, never this entity. */
@Entity
@Table(schema = "customers", name = "customer")
class Customer {

    enum Status { VERIFIED, PENDING, REJECTED }

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private Status status;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    protected Customer() {
        // for JPA
    }

    boolean isVerified() {
        return status == Status.VERIFIED;
    }

    VerificationResult verification() {
        return switch (status) {
            case VERIFIED -> new VerificationResult.Verified(verifiedAt);
            case PENDING -> new VerificationResult.Pending();
            case REJECTED -> new VerificationResult.Rejected(rejectionReason);
        };
    }
}
