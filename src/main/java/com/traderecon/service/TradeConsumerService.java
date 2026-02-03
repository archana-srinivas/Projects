package com.traderecon.service;

import com.traderecon.config.KafkaTopicConfig;
import com.traderecon.dto.TradeDTO;
import com.traderecon.model.Trade;
import com.traderecon.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradeConsumerService {

    private final TradeRepository tradeRepository;
    private final ReconciliationService reconciliationService;

    @KafkaListener(
            topics = KafkaTopicConfig.INTERNAL_TRADES_TOPIC,
            groupId = "trade-recon-group"
    )
    public void consumeInternalTrade(TradeDTO tradeDTO) {
        log.info("Received internal trade from Kafka: {}", tradeDTO.getTradeId());

        try {
            Trade trade = convertToEntity(tradeDTO, "INTERNAL");
            trade.setStatus("PENDING");
            tradeRepository.save(trade);

            log.info("Internal trade saved to database: {}", trade.getTradeId());

            // Trigger reconciliation
            reconciliationService.reconcileTrade(trade);

        } catch (Exception e) {
            log.error("Error processing internal trade: {}", tradeDTO.getTradeId(), e);
        }
    }

    @KafkaListener(
            topics = KafkaTopicConfig.EXTERNAL_TRADES_TOPIC,
            groupId = "trade-recon-group"
    )
    public void consumeExternalTrade(TradeDTO tradeDTO) {
        log.info("Received external trade from Kafka: {}", tradeDTO.getTradeId());

        try {
            Trade trade = convertToEntity(tradeDTO, "EXTERNAL");
            trade.setStatus("PENDING");
            tradeRepository.save(trade);

            log.info("External trade saved to database: {}", trade.getTradeId());

            // Trigger reconciliation
            reconciliationService.reconcileTrade(trade);

        } catch (Exception e) {
            log.error("Error processing external trade: {}", tradeDTO.getTradeId(), e);
        }
    }

    private Trade convertToEntity(TradeDTO dto, String source) {
        Trade trade = new Trade();
        trade.setTradeId(dto.getTradeId());
        trade.setSymbol(dto.getSymbol());
        trade.setQuantity(dto.getQuantity());
        trade.setPrice(dto.getPrice());
        trade.setSide(dto.getSide());
        trade.setTradeDate(dto.getTradeDate());
        trade.setCounterparty(dto.getCounterparty());
        trade.setSource(source);
        trade.setCreatedAt(LocalDateTime.now());
        trade.setUpdatedAt(LocalDateTime.now());
        return trade;
    }
}