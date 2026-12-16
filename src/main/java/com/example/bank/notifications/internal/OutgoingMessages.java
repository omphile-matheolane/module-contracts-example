package com.example.bank.notifications.internal;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** A queue table that a sender would drain. Writes join the listener's transaction. */
@Repository
class OutgoingMessages {

    private final JdbcTemplate jdbc;

    OutgoingMessages(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    void enqueue(UUID customerId, String template) {
        jdbc.update("INSERT INTO notifications.outgoing_message (customer_id, template) VALUES (?, ?)",
                customerId, template);
    }

    int countFor(UUID customerId) {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM notifications.outgoing_message WHERE customer_id = ?",
                Integer.class, customerId);
        return count == null ? 0 : count;
    }
}
