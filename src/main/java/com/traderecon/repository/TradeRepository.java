package com.traderecon.repository;

import com.traderecon.model.Trade;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TradeRepository extends MongoRepository<Trade, String> {

    Optional<Trade> findByTradeId(String tradeId);
    // Add this NEW method
    List<Trade> findByTradeIdAndSource(String tradeId, String source);

    List<Trade> findByStatus(String status);

    List<Trade> findBySource(String source);

    List<Trade> findBySymbol(String symbol);

    List<Trade> findByTradeDateBetween(LocalDateTime startDate, LocalDateTime endDate);

    long countByStatus(String status);
}