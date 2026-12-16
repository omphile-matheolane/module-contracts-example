package com.example.bank.notifications.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bank.EmbeddedPostgresConfiguration;
import com.example.bank.payments.api.PaymentOperations;
import com.example.bank.payments.events.PaymentSettled;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.function.IntSupplier;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;

/** The listener runs after commit, on another thread, and handles each event once. */
@SpringBootTest
@Import(EmbeddedPostgresConfiguration.class)
class SettlementNotifierTest {

    @Autowired
    PaymentOperations payments;

    @Autowired
    OutgoingMessages messages;

    @Autowired
    ApplicationEventPublisher events;

    @Autowired
    TransactionTemplate transactions;

    @Test
    void settlingAPaymentQueuesOneMessageAfterCommit() throws InterruptedException {
        UUID customerId = UUID.randomUUID();
        UUID paymentId = payments.createPayment(customerId, new BigDecimal("42.00"), "ZAR");

        payments.settle(paymentId);

        assertThat(waitFor(() -> messages.countFor(customerId), 1)).isEqualTo(1);
    }

    @Test
    void anEventDeliveredTwiceIsHandledOnce() throws InterruptedException {
        UUID customerId = UUID.randomUUID();
        PaymentSettled event = new PaymentSettled(UUID.randomUUID(), UUID.randomUUID(), customerId,
                new BigDecimal("42.00"), "ZAR", Instant.now());

        // Two deliveries, each in its own transaction, the way an outbox retry would arrive.
        transactions.executeWithoutResult(status -> events.publishEvent(event));
        transactions.executeWithoutResult(status -> events.publishEvent(event));

        waitFor(() -> messages.countFor(customerId), 1);
        Thread.sleep(300); // give a duplicate the chance to land, if it were going to
        assertThat(messages.countFor(customerId)).isEqualTo(1);
    }

    @Test
    void anEventPublishedOutsideATransactionIsNotHandled() throws InterruptedException {
        UUID customerId = UUID.randomUUID();

        // No transaction, and fallbackExecution is not set, so the listener never runs.
        events.publishEvent(new PaymentSettled(UUID.randomUUID(), UUID.randomUUID(), customerId,
                new BigDecimal("42.00"), "ZAR", Instant.now()));

        Thread.sleep(300);
        assertThat(messages.countFor(customerId)).isZero();
    }

    private static int waitFor(IntSupplier count, int expected) throws InterruptedException {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(5));
        int current = count.getAsInt();
        while (current < expected && Instant.now().isBefore(deadline)) {
            Thread.sleep(50);
            current = count.getAsInt();
        }
        return current;
    }
}
