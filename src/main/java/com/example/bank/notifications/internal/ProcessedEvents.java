package com.example.bank.notifications.internal;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Remembers which events each listener has handled, so a repeat delivery is skipped. */
@Repository
class ProcessedEvents {

    private final JdbcTemplate jdbc;

    ProcessedEvents(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** True the first time a listener sees an event, false on every later delivery. */
    boolean markIfNew(String listener, UUID eventId) {
        return jdbc.update("""
                INSERT INTO notifications.processed_event (listener, event_id)
                VALUES (?, ?)
                ON CONFLICT DO NOTHING
                """, listener, eventId) == 1;
    }
}
