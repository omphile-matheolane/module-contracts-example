package com.example.bank.payments.internal;

import com.example.bank.customers.api.CustomerId;
import com.example.bank.customers.api.CustomerNotFoundException;
import com.example.bank.customers.api.CustomerVerification;
import com.example.bank.customers.api.VerificationResult;
import com.example.bank.payments.api.PaymentOperations;
import com.example.bank.payments.events.PaymentSettled;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@SuppressWarnings("removal")
class PaymentService implements PaymentOperations {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository payments;
    private final CustomerVerification verification;
    private final com.example.bank.customers.api.LegacyCustomerChecks legacyChecks;
    private final ApplicationEventPublisher events;
    private final Clock clock = Clock.systemUTC();

    PaymentService(PaymentRepository payments,
                   CustomerVerification verification,
                   com.example.bank.customers.api.LegacyCustomerChecks legacyChecks,
                   ApplicationEventPublisher events) {
        this.payments = payments;
        this.verification = verification;
        this.legacyChecks = legacyChecks;
        this.events = events;
    }

    @Override
    public UUID createPayment(UUID customerId, BigDecimal amount, String currency) {
        return payments.save(new Payment(customerId, amount, currency)).id();
    }

    /** Uses the facade from Listing 1. Nothing is thrown, so the hold is always saved. */
    @Override
    public String placeHold(UUID paymentId) {
        Payment payment = load(paymentId);
        String reason = switch (verification.verificationOf(new CustomerId(payment.customerId()))) {
            case VerificationResult.Verified verified -> "AWAITING_SETTLEMENT";
            case VerificationResult.Pending pending -> "VERIFICATION_PENDING";
            case VerificationResult.Rejected rejected -> "VERIFICATION_REJECTED:" + rejected.reasonCode();
        };
        payment.hold(reason);
        return reason;
    }

    /**
     * The failure from the start of the article. The exception is caught, the
     * method returns normally, and the commit still fails with
     * UnexpectedRollbackException, so the hold never reaches the database.
     */
    public void placeHoldUsingLegacyCheck(UUID paymentId) {
        Payment payment = load(paymentId);
        payment.hold("LEGACY_CHECK");
        try {
            legacyChecks.isVerified(payment.customerId());
        } catch (CustomerNotFoundException e) {
            log.warn("Customer missing, keeping the hold anyway: {}", e.getMessage());
        }
    }

    @Override
    public void settle(UUID paymentId) {
        Payment payment = load(paymentId);
        payment.settle(clock.instant());
        events.publishEvent(new PaymentSettled(UUID.randomUUID(), payment.id(), payment.customerId(),
                payment.amount(), payment.currency(), payment.settledAt()));
    }

    private Payment load(UUID paymentId) {
        return payments.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("No payment " + paymentId));
    }
}
