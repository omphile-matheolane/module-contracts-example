package com.example.bank.payments.events;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.InputStream;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Stored events give no compiler warning when the event type changes. This test
 * reads back a copy of PaymentSettled as it was first published, so renaming
 * or retyping a field fails here before it fails in production.
 */
class PaymentSettledCompatibilityTest {

    private final ObjectMapper json = JsonMapper.builder().findAndAddModules().build();

    @Test
    void aStoredV1EventStillDeserializes() throws Exception {
        try (InputStream stored = getClass().getResourceAsStream("/events/payment-settled-v1.json")) {
            PaymentSettled event = json.readValue(stored, PaymentSettled.class);

            assertThat(event.eventId()).isNotNull();
            assertThat(event.amount()).isEqualByComparingTo(new BigDecimal("250.00"));
            assertThat(event.currency()).isEqualTo("ZAR");
            assertThat(event.settledAt()).isNotNull();
        }
    }
}
