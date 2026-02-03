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
@Document(collection = "trades")
public class Trade {

    @Id
    private String id;

    private String tradeId;
    private String symbol;
    private BigDecimal quantity;
    private BigDecimal price;
    private String side; // BUY or SELL
    private LocalDateTime tradeDate;
    private String counterparty;
    private String status; // PENDING, MATCHED, UNMATCHED
    private String source; // INTERNAL or EXTERNAL

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}