package com.ghassen.cryptoai.positions.dto;

import java.math.BigDecimal;

public record UpdatePositionRequest(
        BigDecimal stopLoss,
        BigDecimal takeProfit,
        String notes
) {}
