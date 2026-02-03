package com.traderecon.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reconciliation_results")
public class ReconciliationResult {

    @Id
    private String id;

    private String internalTradeId;
    private String externalTradeId;
    private String status; // MATCHED, UNMATCHED, DISCREPANCY
    private String discrepancyType; // PRICE, QUANTITY, MISSING, etc.
    private String discrepancyDetails;

    private BigDecimal priceDifference;
    private BigDecimal quantityDifference;

    private LocalDateTime reconciledAt;
    private LocalDateTime createdAt;
}