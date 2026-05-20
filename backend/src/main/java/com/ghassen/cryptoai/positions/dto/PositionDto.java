package com.ghassen.cryptoai.positions.dto;

import com.ghassen.cryptoai.domain.Position;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

public record PositionDto(
        Long id,
        String symbol,
        String side,
        BigDecimal entryPrice,
        BigDecimal quantity,
        Instant entryAt,
        String status,
        BigDecimal exitPrice,
        Instant exitAt,
        BigDecimal stopLoss,
        BigDecimal takeProfit,
        String notes,
        String createdVia,
        BigDecimal currentPrice,
        BigDecimal unrealizedPnl,
        BigDecimal unrealizedPnlPct,
        BigDecimal realizedPnl
) {
    public static PositionDto from(Position p, BigDecimal currentPrice) {
        BigDecimal unrealized = null, unrealizedPct = null, realized = null;

        if (p.getStatus() != null && p.getStatus().name().equals("OPEN") && currentPrice != null && currentPrice.signum() > 0) {
            unrealized = pnl(p.getEntryPrice(), currentPrice, p.getQuantity(), p.getSide().name());
            unrealizedPct = pnlPct(p.getEntryPrice(), currentPrice, p.getSide().name());
        }
        if (p.getStatus() != null && p.getStatus().name().equals("CLOSED") && p.getExitPrice() != null) {
            realized = pnl(p.getEntryPrice(), p.getExitPrice(), p.getQuantity(), p.getSide().name());
        }

        return new PositionDto(
                p.getId(), p.getSymbol(), p.getSide() != null ? p.getSide().name() : null,
                p.getEntryPrice(), p.getQuantity(), p.getEntryAt(),
                p.getStatus() != null ? p.getStatus().name() : null,
                p.getExitPrice(), p.getExitAt(),
                p.getStopLoss(), p.getTakeProfit(), p.getNotes(),
                p.getCreatedVia() != null ? p.getCreatedVia().name() : null,
                currentPrice, unrealized, unrealizedPct, realized
        );
    }

    private static BigDecimal pnl(BigDecimal entry, BigDecimal current, BigDecimal qty, String side) {
        if (entry == null || current == null || qty == null) return null;
        BigDecimal diff = "LONG".equalsIgnoreCase(side)
                ? current.subtract(entry)
                : entry.subtract(current);
        return diff.multiply(qty).setScale(8, RoundingMode.HALF_UP);
    }

    private static BigDecimal pnlPct(BigDecimal entry, BigDecimal current, String side) {
        if (entry == null || current == null || entry.signum() == 0) return null;
        BigDecimal pct = current.divide(entry, 8, RoundingMode.HALF_UP)
                .subtract(BigDecimal.ONE)
                .multiply(BigDecimal.valueOf(100));
        if ("SHORT".equalsIgnoreCase(side)) pct = pct.negate();
        return pct.setScale(4, RoundingMode.HALF_UP);
    }
}
