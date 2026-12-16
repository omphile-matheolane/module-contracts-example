package com.example.bank.notifications.internal;

import com.example.bank.payments.events.PaymentSettled;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Listing 2. Runs after the Payments transaction commits, on another thread, in
 * a transaction of its own. A failure here can no longer roll back the payment.
 */
@Component
class SettlementNotifier {

    private final ProcessedEvents processedEvents;
    private final OutgoingMessages messages;

    SettlementNotifier(ProcessedEvents processedEvents, OutgoingMessages messages) {
        this.processedEvents = processedEvents;
        this.messages = messages;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener
    public void on(PaymentSettled event) {
        // INSERT ... ON CONFLICT DO NOTHING; false if this event was seen before
        if (processedEvents.markIfNew("settlement-notifier", event.eventId())) {
            messages.enqueue(event.customerId(), "payment-settled");
        }
    }
}
