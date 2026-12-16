package com.example.bank.payments.internal;

import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    boolean existsByCustomerIdAndStatusIn(UUID customerId, Collection<Payment.Status> statuses);
}
