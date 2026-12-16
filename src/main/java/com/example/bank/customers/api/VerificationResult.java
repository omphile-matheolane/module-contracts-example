package com.example.bank.customers.api;

import java.time.Instant;

/**
 * Every outcome a caller has to handle. Sealed, so an exhaustive switch stops
 * compiling when Customers adds an outcome, and the compiler lists each caller.
 */
public sealed interface VerificationResult {

    record Verified(Instant verifiedAt) implements VerificationResult {}

    record Pending() implements VerificationResult {}

    record Rejected(String reasonCode) implements VerificationResult {}
}
