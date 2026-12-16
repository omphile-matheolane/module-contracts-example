package com.example.bank.payments.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "payments", name = "payment")
class Payment {

    enum Status { PENDING, ON_HOLD, SETTLED }

    @Id
    private UUID id;

    @Column(name = "customer_id")
    private UUID customerId;

    private BigDecimal amount;

    private String currency;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "hold_reason")
    private String holdReason;

    @Column(name = "settled_at")
    private Instant settledAt;

    protected Payment() {
        // for JPA
    }

    Payment(UUID customerId, BigDecimal amount, String currency) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.amount = amount;
        this.currency = currency;
        this.status = Status.PENDING;
    }

    void hold(String reason) {
        this.status = Status.ON_HOLD;
        this.holdReason = reason;
    }

    void settle(Instant at) {
        this.status = Status.SETTLED;
        this.settledAt = at;
    }

    UUID id() { return id; }
    UUID customerId() { return customerId; }
    BigDecimal amount() { return amount; }
    String currency() { return currency; }
    Status status() { return status; }
    String holdReason() { return holdReason; }
    Instant settledAt() { return settledAt; }
}
