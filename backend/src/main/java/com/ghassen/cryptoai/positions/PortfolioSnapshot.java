package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.positions.dto.PositionDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record PortfolioSnapshot(
        List<PositionDto> openPositions,
        BigDecimal totalUnrealizedPnl,
        Map<String, BigDecimal> exposureBySymbol,
        int openCount,
        int closedCount
) {
}
