package com.traderecon.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String INTERNAL_TRADES_TOPIC = "internal-trades";
    public static final String EXTERNAL_TRADES_TOPIC = "external-trades";
    public static final String RECONCILIATION_RESULTS_TOPIC = "reconciliation-results";
    public static final String DISCREPANCY_ALERTS_TOPIC = "discrepancy-alerts";

    @Bean
    public NewTopic internalTradesTopic() {
        return TopicBuilder.name(INTERNAL_TRADES_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic externalTradesTopic() {
        return TopicBuilder.name(EXTERNAL_TRADES_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic reconciliationResultsTopic() {
        return TopicBuilder.name(RECONCILIATION_RESULTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic discrepancyAlertsTopic() {
        return TopicBuilder.name(DISCREPANCY_ALERTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}