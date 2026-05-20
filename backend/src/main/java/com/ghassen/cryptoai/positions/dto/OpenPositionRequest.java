package com.ghassen.cryptoai.positions.dto;

import com.ghassen.cryptoai.domain.CreatedVia;

import java.math.BigDecimal;

public record OpenPositionRequest(
        String symbol,
        String side,
        BigDecimal entryPrice,
        BigDecimal quantity,
        BigDecimal stopLoss,
        BigDecimal takeProfit,
        String notes,
        CreatedVia createdVia
) {
}
