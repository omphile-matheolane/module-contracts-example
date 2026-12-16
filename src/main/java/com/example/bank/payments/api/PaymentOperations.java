package com.example.bank.payments.api;

import java.math.BigDecimal;
import java.util.UUID;

/** The facade other modules, and the demo runner, use to work with payments. */
public interface PaymentOperations {

    UUID createPayment(UUID customerId, BigDecimal amount, String currency);

    /** Places a hold on the transfer and returns the reason recorded with it. */
    String placeHold(UUID paymentId);

    /** Settles the payment and publishes {@code PaymentSettled}. */
    void settle(UUID paymentId);
}
