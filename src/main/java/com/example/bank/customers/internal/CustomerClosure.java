package com.example.bank.customers.internal;

import com.example.bank.customers.api.CustomerId;
import com.example.bank.customers.api.PendingTransfers;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Customers needs to know about pending transfers before closing an account.
 * It calls its own PendingTransfers interface, and Payments provides the
 * implementation, so Payments depends on Customers and nothing points back.
 */
@Service
class CustomerClosure {

    private final PendingTransfers pendingTransfers;

    CustomerClosure(PendingTransfers pendingTransfers) {
        this.pendingTransfers = pendingTransfers;
    }

    boolean canClose(UUID customerId) {
        return !pendingTransfers.hasPendingTransfers(new CustomerId(customerId));
    }
}
