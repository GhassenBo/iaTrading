package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.domain.*;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RulesTest {

    @Test
    void volumeSpikeTriggersAtHighRatio() {
        IndicatorSnapshot snap = IndicatorSnapshot.builder()
                .relativeVolume(new BigDecimal("4.5")).build();
        MarketContext ctx = MarketContext.builder()
                .symbol("BTCUSDT")
                .indicators(Map.of("1h", snap))
                .build();
        Optional<OpportunitySignal> result = new VolumeSpikeRule().evaluate(ctx);
        assertThat(result).isPresent();
        assertThat(result.get().strength()).isEqualTo(SignalStrength.HIGH);
    }

    @Test
    void volumeSpikeNoTriggerBelowThreshold() {
        IndicatorSnapshot snap = IndicatorSnapshot.builder()
                .relativeVolume(new BigDecimal("1.5")).build();
        MarketContext ctx = MarketContext.builder()
                .symbol("BTCUSDT")
                .indicators(Map.of("1h", snap))
                .build();
        assertThat(new VolumeSpikeRule().evaluate(ctx)).isEmpty();
    }

    @Test
    void rsiExtremeTriggersOnOverboughtRollover() {
        IndicatorSnapshot snap = IndicatorSnapshot.builder()
                .rsi(new BigDecimal("78"))
                .rsiPrev(new BigDecimal("80"))
                .build();
        MarketContext ctx = MarketContext.builder()
                .symbol("BTCUSDT")
                .indicators(Map.of("1h", snap))
                .build();
        Optional<OpportunitySignal> result = new RsiExtremeRule().evaluate(ctx);
        assertThat(result).isPresent();
        assertThat(result.get().description()).contains("overbought");
    }

    @Test
    void priceApproachingStopLossTriggersHigh() {
        Position p = Position.builder().id(7L).symbol("BTCUSDT").side(Side.LONG)
                .entryPrice(new BigDecimal("65000"))
                .stopLoss(new BigDecimal("64000"))
                .quantity(new BigDecimal("0.1"))
                .status(PositionStatus.OPEN).entryAt(Instant.now())
                .createdVia(CreatedVia.WEB).build();
        MarketContext ctx = MarketContext.builder()
                .symbol("BTCUSDT")
                .currentPrice(new BigDecimal("64100"))
                .openPositions(List.of(p))
                .indicators(Map.of())
                .build();
        Optional<OpportunitySignal> result = new PriceApproachesPositionLevelRule().evaluate(ctx);
        assertThat(result).isPresent();
        assertThat(result.get().strength()).isEqualTo(SignalStrength.HIGH);
        assertThat(result.get().details().get("level")).isEqualTo("stop_loss");
    }

    @Test
    void multiTfAlignmentBullishAllAbove60() {
        Map<String, IndicatorSnapshot> ind = Map.of(
                "1h", IndicatorSnapshot.builder().rsi(new BigDecimal("65")).build(),
                "4h", IndicatorSnapshot.builder().rsi(new BigDecimal("70")).build(),
                "1d", IndicatorSnapshot.builder().rsi(new BigDecimal("63")).build()
        );
        MarketContext ctx = MarketContext.builder().symbol("BTCUSDT").indicators(ind).build();
        Optional<OpportunitySignal> result = new MultiTimeframeAlignmentRule().evaluate(ctx);
        assertThat(result).isPresent();
        assertThat(result.get().details().get("direction")).isEqualTo("bullish");
    }

    @Test
    void fundingRateExtremeHotSignal() {
        MarketContext ctx = MarketContext.builder().symbol("BTCUSDT")
                .indicators(Map.of())
                .fundingRate(new BigDecimal("0.001"))
                .build();
        Optional<OpportunitySignal> result = new FundingRateExtremeRule().evaluate(ctx);
        assertThat(result).isPresent();
        assertThat(result.get().description()).contains("hot");
    }
}
