package com.example.product_service;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Remembers which events were already handled, so redelivered events do nothing. */
@Component
public class ProcessedEvents {

    private final JdbcTemplate jdbcTemplate;

    public ProcessedEvents(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS processed_events ("
                + "event_key VARCHAR(100) PRIMARY KEY, "
                + "processed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
    }

    /** @return true if the key is new, false if it was already processed */
    public boolean markProcessed(String eventKey) {
        try {
            jdbcTemplate.update("INSERT INTO processed_events (event_key) VALUES (?)", eventKey);
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }
}