package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

@Component
public class KeyLevelTouchRule implements OpportunityRule {

    private static final BigDecimal PROXIMITY_PCT = BigDecimal.valueOf(0.005);

    @Override public String name() { return "KeyLevelTouch"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot snap = ctx.getIndicators().get("1h");
        if (snap == null || snap.getLatestClose() == null) return Optional.empty();
        BigDecimal close = snap.getLatestClose();

        if (snap.getSma50() != null && near(close, snap.getSma50())) {
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.MEDIUM,
                    "Price testing SMA50 (%s)".formatted(snap.getSma50()),
                    Map.of("level", "SMA50", "levelPrice", snap.getSma50(), "currentPrice", close)
            ));
        }
        if (snap.getSma200() != null && near(close, snap.getSma200())) {
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.MEDIUM,
                    "Price testing SMA200 (%s)".formatted(snap.getSma200()),
                    Map.of("level", "SMA200", "levelPrice", snap.getSma200(), "currentPrice", close)
            ));
        }
        return Optional.empty();
    }

    private boolean near(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) return false;
        BigDecimal d = a.subtract(b).abs().divide(b, 8, RoundingMode.HALF_UP);
        return d.compareTo(PROXIMITY_PCT) <= 0;
    }
}
