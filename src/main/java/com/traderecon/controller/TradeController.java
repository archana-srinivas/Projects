package com.traderecon.controller;

import com.traderecon.dto.TradeDTO;
import com.traderecon.model.Trade;
import com.traderecon.repository.TradeRepository;
import com.traderecon.service.TradeProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
@Slf4j
public class TradeController {

    private final TradeProducerService tradeProducerService;
    private final TradeRepository tradeRepository;

    @PostMapping("/internal")
    public ResponseEntity<Map<String, String>> submitInternalTrade(@RequestBody TradeDTO tradeDTO) {
        log.info("Received internal trade: {}", tradeDTO.getTradeId());
        tradeDTO.setSource("INTERNAL");
        tradeProducerService.sendInternalTrade(tradeDTO);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Internal trade submitted to Kafka",
                "tradeId", tradeDTO.getTradeId()
        ));
    }

    @PostMapping("/external")
    public ResponseEntity<Map<String, String>> submitExternalTrade(@RequestBody TradeDTO tradeDTO) {
        log.info("Received external trade: {}", tradeDTO.getTradeId());
        tradeDTO.setSource("EXTERNAL");
        tradeProducerService.sendExternalTrade(tradeDTO);

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "External trade submitted to Kafka",
                "tradeId", tradeDTO.getTradeId()
        ));
    }

    @GetMapping
    public ResponseEntity<List<Trade>> getAllTrades() {
        return ResponseEntity.ok(tradeRepository.findAll());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Trade>> getTradesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(tradeRepository.findByStatus(status));
    }

    @GetMapping("/source/{source}")
    public ResponseEntity<List<Trade>> getTradesBySource(@PathVariable String source) {
        return ResponseEntity.ok(tradeRepository.findBySource(source));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTradeStats() {
        long total = tradeRepository.count();
        long matched = tradeRepository.countByStatus("MATCHED");
        long unmatched = tradeRepository.countByStatus("UNMATCHED");
        long pending = tradeRepository.countByStatus("PENDING");

        double matchRate = total > 0 ? (matched * 100.0 / total) : 0.0;

        return ResponseEntity.ok(Map.of(
                "totalTrades", total,
                "matched", matched,
                "unmatched", unmatched,
                "pending", pending,
                "matchRate", String.format("%.2f%%", matchRate),
                "timestamp", LocalDateTime.now()
        ));
    }
}