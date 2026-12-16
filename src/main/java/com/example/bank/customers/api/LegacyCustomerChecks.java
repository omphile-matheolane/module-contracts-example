package com.example.bank.customers.api;

import java.util.UUID;

/**
 * The method the article starts with. It throws for a missing customer, and
 * because it joins the caller's transaction, that exception marks the caller's
 * work for rollback even when the caller catches it.
 *
 * @deprecated use {@link CustomerVerification#verificationOf(CustomerId)}
 */
@Deprecated(forRemoval = true)
public interface LegacyCustomerChecks {

    /** @throws CustomerNotFoundException if no such customer exists */
    boolean isVerified(UUID customerId);
}
