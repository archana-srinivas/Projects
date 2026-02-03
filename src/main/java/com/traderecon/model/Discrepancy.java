package com.traderecon.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "discrepancies")
public class Discrepancy {

    @Id
    private String id;

    private String tradeId;
    private String type; // PRICE_MISMATCH, QUANTITY_MISMATCH, MISSING_TRADE, etc.
    private String severity; // HIGH, MEDIUM, LOW
    private String description;
    private String status; // OPEN, RESOLVED, IGNORED

    private String internalValue;
    private String externalValue;

    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    private String resolution;
}