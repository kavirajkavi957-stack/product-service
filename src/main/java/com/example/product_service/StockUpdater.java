package com.example.product_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockUpdater {

    private static final Logger log = LoggerFactory.getLogger(StockUpdater.class);

    private final JdbcTemplate jdbcTemplate;

    public StockUpdater(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @KafkaListener(topics = "order-created")
    public void onOrderCreated(String message) {
        String[] parts = message.split(",");
        long orderId = Long.parseLong(parts[0].trim());
        long productId = Long.parseLong(parts[1].trim());
        int quantity = Integer.parseInt(parts[2].trim());

        int rows = jdbcTemplate.update(
                "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantity, productId, quantity);

        if (rows == 1) {
            log.info("Order {}: reduced stock of product {} by {}", orderId, productId, quantity);
        } else {
            log.warn("Order {}: could not reduce stock of product {} by {} (missing or not enough stock)",
                    orderId, productId, quantity);
        }
    }
}