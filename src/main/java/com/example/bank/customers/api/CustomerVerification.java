package com.example.bank.customers.api;

/** The identity check other modules call before they act on a customer. */
public interface CustomerVerification {

    /**
     * Never throws for a missing or rejected customer; those come back as
     * {@link VerificationResult.Rejected}, so the caller's transaction is untouched.
     */
    VerificationResult verificationOf(CustomerId customerId);
}
