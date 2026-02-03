package com.traderecon.service;

import com.traderecon.config.KafkaTopicConfig;
import com.traderecon.dto.TradeDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradeProducerService {

    private final KafkaTemplate<String, TradeDTO> kafkaTemplate;

    public void sendInternalTrade(TradeDTO trade) {
        log.info("Sending internal trade to Kafka: {}", trade.getTradeId());

        CompletableFuture<SendResult<String, TradeDTO>> future =
                kafkaTemplate.send(KafkaTopicConfig.INTERNAL_TRADES_TOPIC, trade.getTradeId(), trade);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Internal trade sent successfully: {} to partition {}",
                        trade.getTradeId(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to send internal trade: {}", trade.getTradeId(), ex);
            }
        });
    }

    public void sendExternalTrade(TradeDTO trade) {
        log.info("Sending external trade to Kafka: {}", trade.getTradeId());

        CompletableFuture<SendResult<String, TradeDTO>> future =
                kafkaTemplate.send(KafkaTopicConfig.EXTERNAL_TRADES_TOPIC, trade.getTradeId(), trade);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("External trade sent successfully: {} to partition {}",
                        trade.getTradeId(),
                        result.getRecordMetadata().partition());
            } else {
                log.error("Failed to send external trade: {}", trade.getTradeId(), ex);
            }
        });
    }
}