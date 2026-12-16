package com.example.bank.customers.internal;

import com.example.bank.customers.api.CustomerId;
import com.example.bank.customers.api.CustomerNotFoundException;
import com.example.bank.customers.api.CustomerVerification;
import com.example.bank.customers.api.VerificationResult;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Package-private: other modules reach it only through the contract interfaces. */
@Service
@Transactional(readOnly = true)
@SuppressWarnings("removal")
class CustomerVerificationService
        implements CustomerVerification, com.example.bank.customers.api.LegacyCustomerChecks {

    private final CustomerRepository customers;

    CustomerVerificationService(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    public VerificationResult verificationOf(CustomerId customerId) {
        return customers.findById(customerId.value())
                .map(Customer::verification)
                .orElseGet(() -> new VerificationResult.Rejected("CUSTOMER_NOT_FOUND"));
    }

    /**
     * Joins the caller's transaction (default REQUIRED propagation). Throwing here
     * marks that shared transaction rollback-only, whatever the caller does next.
     */
    @Override
    public boolean isVerified(UUID customerId) {
        return customers.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId))
                .isVerified();
    }
}
