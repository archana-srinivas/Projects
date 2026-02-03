package com.traderecon.service;

import com.traderecon.model.Discrepancy;
import com.traderecon.model.ReconciliationResult;
import com.traderecon.model.Trade;
import com.traderecon.repository.DiscrepancyRepository;
import com.traderecon.repository.ReconciliationResultRepository;
import com.traderecon.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;  // ← ADD THIS LINE
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReconciliationService {

    private final TradeRepository tradeRepository;
    private final ReconciliationResultRepository reconciliationResultRepository;
    private final DiscrepancyRepository discrepancyRepository;

    public void reconcileTrade(Trade trade) {
        log.info("Starting reconciliation for trade: {}", trade.getTradeId());

        // Find matching trade from opposite source
        String oppositeSource = trade.getSource().equals("INTERNAL") ? "EXTERNAL" : "INTERNAL";
        List<Trade> matchingTrades = tradeRepository.findByTradeIdAndSource(trade.getTradeId(), oppositeSource);

        if (matchingTrades.isEmpty()) {
            log.info("No matching trade found yet for: {}", trade.getTradeId());
            return;
        }

        Trade matchingTrade = matchingTrades.get(0);
        log.info("Found matching trade: {} from {}", matchingTrade.getTradeId(), matchingTrade.getSource());

        // Perform reconciliation
        ReconciliationResult result = new ReconciliationResult();
        result.setInternalTradeId(trade.getSource().equals("INTERNAL") ? trade.getId() : matchingTrade.getId());
        result.setExternalTradeId(trade.getSource().equals("EXTERNAL") ? trade.getId() : matchingTrade.getId());
        result.setReconciledAt(LocalDateTime.now());
        result.setCreatedAt(LocalDateTime.now());

        // Check for discrepancies
        boolean hasDiscrepancy = false;
        StringBuilder discrepancyDetails = new StringBuilder();

        // Price check
        BigDecimal priceDiff = trade.getPrice().subtract(matchingTrade.getPrice()).abs();
        if (priceDiff.compareTo(BigDecimal.ZERO) > 0) {
            hasDiscrepancy = true;
            discrepancyDetails.append("Price mismatch: ")
                    .append(trade.getPrice()).append(" vs ")
                    .append(matchingTrade.getPrice()).append("; ");
            result.setPriceDifference(priceDiff);

            createDiscrepancy(trade, matchingTrade, "PRICE_MISMATCH",
                    "Price difference: " + priceDiff);
        }

        // Quantity check
        BigDecimal qtyDiff = trade.getQuantity().subtract(matchingTrade.getQuantity()).abs();
        if (qtyDiff.compareTo(BigDecimal.ZERO) > 0) {
            hasDiscrepancy = true;
            discrepancyDetails.append("Quantity mismatch: ")
                    .append(trade.getQuantity()).append(" vs ")
                    .append(matchingTrade.getQuantity());
            result.setQuantityDifference(qtyDiff);

            createDiscrepancy(trade, matchingTrade, "QUANTITY_MISMATCH",
                    "Quantity difference: " + qtyDiff);
        }

        if (hasDiscrepancy) {
            result.setStatus("DISCREPANCY");
            result.setDiscrepancyType("MISMATCH");
            result.setDiscrepancyDetails(discrepancyDetails.toString());

            trade.setStatus("UNMATCHED");
            matchingTrade.setStatus("UNMATCHED");

            log.warn("Discrepancy found for trade: {} - {}", trade.getTradeId(), discrepancyDetails);
        } else {
            result.setStatus("MATCHED");
            trade.setStatus("MATCHED");
            matchingTrade.setStatus("MATCHED");

            log.info("Trade successfully matched: {}", trade.getTradeId());
        }

        // Save results
        reconciliationResultRepository.save(result);
        tradeRepository.save(trade);
        tradeRepository.save(matchingTrade);

        log.info("Reconciliation completed for trade: {} with status: {}",
                trade.getTradeId(), result.getStatus());
    }

    private void createDiscrepancy(Trade trade1, Trade trade2, String type, String description) {
        Discrepancy discrepancy = new Discrepancy();
        discrepancy.setTradeId(trade1.getTradeId());
        discrepancy.setType(type);
        discrepancy.setSeverity("MEDIUM");
        discrepancy.setDescription(description);
        discrepancy.setStatus("OPEN");
        discrepancy.setInternalValue(trade1.getSource().equals("INTERNAL") ?
                trade1.getPrice().toString() : trade2.getPrice().toString());
        discrepancy.setExternalValue(trade1.getSource().equals("EXTERNAL") ?
                trade1.getPrice().toString() : trade2.getPrice().toString());
        discrepancy.setDetectedAt(LocalDateTime.now());

        discrepancyRepository.save(discrepancy);
        log.info("Discrepancy created: {} for trade: {}", type, trade1.getTradeId());
    }
}