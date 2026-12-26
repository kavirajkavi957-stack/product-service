package com.example.product_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Saga compensation: a failed payment gives the reserved stock back, exactly once. */
@Component
public class StockCompensator {

    private static final Logger log = LoggerFactory.getLogger(StockCompensator.class);

    private final JdbcTemplate jdbcTemplate;
    private final ProcessedEvents processedEvents;

    public StockCompensator(JdbcTemplate jdbcTemplate, ProcessedEvents processedEvents) {
        this.jdbcTemplate = jdbcTemplate;
        this.processedEvents = processedEvents;
    }

    @KafkaListener(topics = "payment-failed")
    @Transactional
    public void onPaymentFailed(String message) {
        String[] parts = message.split(",");
        long orderId = Long.parseLong(parts[0].trim());
        long productId = Long.parseLong(parts[1].trim());
        int quantity = Integer.parseInt(parts[2].trim());

        if (!processedEvents.markProcessed("restore:" + orderId)) {
            log.info("Order {}: duplicate payment-failed event ignored", orderId);
            return;
        }

        int rows = jdbcTemplate.update(
                "UPDATE product SET stock = stock + ? WHERE id = ?", quantity, productId);
        log.info("Order {}: payment failed, restored {} units of product {} (rows: {})",
                orderId, quantity, productId, rows);
    }
}