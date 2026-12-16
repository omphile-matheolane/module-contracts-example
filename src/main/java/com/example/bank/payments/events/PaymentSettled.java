package com.example.bank.payments.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Published by Payments after a payment settles. Every field is part of the
 * contract, so it carries what listeners need to act on and nothing they would
 * only display. {@code eventId} lets listeners skip an event delivered twice.
 */
public record PaymentSettled(UUID eventId, UUID paymentId, UUID customerId,
        BigDecimal amount, String currency, Instant settledAt) {}
