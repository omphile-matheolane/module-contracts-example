package com.example.bank.payments.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.bank.EmbeddedPostgresConfiguration;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.UnexpectedRollbackException;

/**
 * The failure the article opens with, and the fix. No customer exists for
 * either payment, so both checks fail; only the facade lets the hold survive.
 */
@SpringBootTest
@Import(EmbeddedPostgresConfiguration.class)
class FacadeRollbackTest {

    @Autowired
    PaymentService payments;

    @Autowired
    PaymentRepository repository;

    @Test
    void legacyCheckThatThrowsRollsBackTheCallersHoldEvenWhenTheCallerCatchesIt() {
        UUID paymentId = payments.createPayment(UUID.randomUUID(), new BigDecimal("100.00"), "ZAR");

        assertThatThrownBy(() -> payments.placeHoldUsingLegacyCheck(paymentId))
                .isInstanceOf(UnexpectedRollbackException.class);

        Payment payment = repository.findById(paymentId).orElseThrow();
        assertThat(payment.status()).isEqualTo(Payment.Status.PENDING);
        assertThat(payment.holdReason()).isNull();
    }

    @Test
    void facadeReturnsRejectedSoTheHoldIsSaved() {
        UUID paymentId = payments.createPayment(UUID.randomUUID(), new BigDecimal("100.00"), "ZAR");

        String reason = payments.placeHold(paymentId);

        assertThat(reason).isEqualTo("VERIFICATION_REJECTED:CUSTOMER_NOT_FOUND");
        Payment payment = repository.findById(paymentId).orElseThrow();
        assertThat(payment.status()).isEqualTo(Payment.Status.ON_HOLD);
        assertThat(payment.holdReason()).isEqualTo(reason);
    }
}
