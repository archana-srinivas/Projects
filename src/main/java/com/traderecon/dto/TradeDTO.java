package com.traderecon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeDTO {

    private String tradeId;
    private String symbol;
    private BigDecimal quantity;
    private BigDecimal price;
    private String side; // BUY or SELL
    private LocalDateTime tradeDate;
    private String counterparty;
    private String source; // INTERNAL or EXTERNAL
}