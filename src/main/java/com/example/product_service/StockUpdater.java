package com.example.product_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Saga step 1: reserve the stock, then tell the others whether it worked. */
@Component
public class StockUpdater {

    public static final String STOCK_RESERVED = "stock-reserved";
    public static final String STOCK_REJECTED = "stock-rejected";
    private static final Logger log = LoggerFactory.getLogger(StockUpdater.class);

    private final JdbcTemplate jdbcTemplate;
    private final ProcessedEvents processedEvents;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public StockUpdater(JdbcTemplate jdbcTemplate,
                        ProcessedEvents processedEvents,
                        KafkaTemplate<String, String> kafkaTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.processedEvents = processedEvents;
        this.kafkaTemplate = kafkaTemplate;
    }

    // message format: orderId,productId,quantity,total
    @KafkaListener(topics = "order-created")
    @Transactional
    public void onOrderCreated(String message) {
        String[] parts = message.split(",");
        long orderId = Long.parseLong(parts[0].trim());
        long productId = Long.parseLong(parts[1].trim());
        int quantity = Integer.parseInt(parts[2].trim());

        if (!processedEvents.markProcessed("reserve:" + orderId)) {
            log.info("Order {}: duplicate order-created event ignored", orderId);
            return;
        }

        int rows = jdbcTemplate.update(
                "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantity, productId, quantity);

        if (rows == 1) {
            log.info("Order {}: reserved {} units of product {}", orderId, quantity, productId);
            kafkaTemplate.send(STOCK_RESERVED, String.valueOf(orderId), message);
        } else {
            log.warn("Order {}: cannot reserve {} units of product {} (missing or not enough stock)",
                    orderId, quantity, productId);
            kafkaTemplate.send(STOCK_REJECTED, String.valueOf(orderId), message);
        }
    }
}