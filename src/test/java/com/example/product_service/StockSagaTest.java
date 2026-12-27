package com.example.product_service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StockSagaTest {

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final ProcessedEvents events = mock(ProcessedEvents.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    private final StockUpdater updater = new StockUpdater(jdbc, events, kafka);
    private final StockCompensator compensator = new StockCompensator(jdbc, events);
    private final String message = "1,10,2,500";

    @Test
    void reservesStock() {
        when(events.markProcessed("reserve:1")).thenReturn(true);
        when(jdbc.update(anyString(), eq(2), eq(10L), eq(2))).thenReturn(1);
        updater.onOrderCreated(message);
        verify(kafka).send("stock-reserved", "1", message);
    }

    @Test
    void rejectsWhenNotEnoughStock() {
        when(events.markProcessed("reserve:1")).thenReturn(true);
        when(jdbc.update(anyString(), eq(2), eq(10L), eq(2))).thenReturn(0);
        updater.onOrderCreated(message);
        verify(kafka).send("stock-rejected", "1", message);
    }

    @Test
    void restoresStockAfterFailedPayment() {
        when(events.markProcessed("restore:1")).thenReturn(true);
        compensator.onPaymentFailed(message);
        verify(jdbc).update(anyString(), eq(2), eq(10L));
    }

    @Test
    void ignoresDuplicateEvents() {
        updater.onOrderCreated(message);
        compensator.onPaymentFailed(message);
        verifyNoInteractions(jdbc, kafka);
    }
}
