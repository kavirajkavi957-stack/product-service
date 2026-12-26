package com.example.product_service;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    @Bean
    public NewTopic stockReservedTopic() {
        return TopicBuilder.name(StockUpdater.STOCK_RESERVED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic stockRejectedTopic() {
        return TopicBuilder.name(StockUpdater.STOCK_REJECTED).partitions(1).replicas(1).build();
    }
}