package com.example.bank.payments.internal;

import com.example.bank.customers.api.CustomerId;
import com.example.bank.customers.api.PendingTransfers;
import java.util.EnumSet;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Payments implements an interface that Customers declared, so the dependency points one way. */
@Component
@Transactional(readOnly = true)
class PendingTransfersAdapter implements PendingTransfers {

    private final PaymentRepository payments;

    PendingTransfersAdapter(PaymentRepository payments) {
        this.payments = payments;
    }

    @Override
    public boolean hasPendingTransfers(CustomerId customerId) {
        return payments.existsByCustomerIdAndStatusIn(customerId.value(),
                EnumSet.of(Payment.Status.PENDING, Payment.Status.ON_HOLD));
    }
}
