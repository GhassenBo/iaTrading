package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.domain.CreatedVia;
import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.domain.PositionStatus;
import com.ghassen.cryptoai.domain.Side;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PositionPnlTest {

    @Test
    void longPositionWithProfit() {
        Position p = build(Side.LONG, "100", "1");
        PositionDto dto = PositionDto.from(p, new BigDecimal("110"));
        assertThat(dto.unrealizedPnl()).isEqualByComparingTo("10");
        assertThat(dto.unrealizedPnlPct()).isEqualByComparingTo("10.0000");
    }

    @Test
    void longPositionWithLoss() {
        Position p = build(Side.LONG, "100", "2");
        PositionDto dto = PositionDto.from(p, new BigDecimal("80"));
        assertThat(dto.unrealizedPnl()).isEqualByComparingTo("-40");
        assertThat(dto.unrealizedPnlPct()).isEqualByComparingTo("-20.0000");
    }

    @Test
    void shortPositionWithProfit() {
        Position p = build(Side.SHORT, "100", "1");
        PositionDto dto = PositionDto.from(p, new BigDecimal("90"));
        assertThat(dto.unrealizedPnl()).isEqualByComparingTo("10");
        assertThat(dto.unrealizedPnlPct()).isEqualByComparingTo("10.0000");
    }

    @Test
    void shortPositionWithLoss() {
        Position p = build(Side.SHORT, "100", "1");
        PositionDto dto = PositionDto.from(p, new BigDecimal("120"));
        assertThat(dto.unrealizedPnl()).isEqualByComparingTo("-20");
        assertThat(dto.unrealizedPnlPct()).isEqualByComparingTo("-20.0000");
    }

    @Test
    void zeroCurrentPriceGivesNoPnl() {
        Position p = build(Side.LONG, "100", "1");
        PositionDto dto = PositionDto.from(p, BigDecimal.ZERO);
        assertThat(dto.unrealizedPnl()).isNull();
        assertThat(dto.unrealizedPnlPct()).isNull();
    }

    private Position build(Side side, String entry, String qty) {
        return Position.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .side(side)
                .entryPrice(new BigDecimal(entry))
                .quantity(new BigDecimal(qty))
                .entryAt(Instant.now())
                .status(PositionStatus.OPEN)
                .createdVia(CreatedVia.WEB)
                .build();
    }
}
