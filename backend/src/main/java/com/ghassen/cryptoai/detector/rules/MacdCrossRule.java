package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Component
public class MacdCrossRule implements OpportunityRule {

    @Override public String name() { return "MacdCross"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot snap = ctx.getIndicators().get("1h");
        if (snap == null || snap.getMacdHistogram() == null) return Optional.empty();
        // Detect histogram sign change vs previous - we use the current sign vs whether
        // it's small (just crossed). Simple proxy: hist is small but non-zero.
        BigDecimal hist = snap.getMacdHistogram();
        BigDecimal absHist = hist.abs();
        BigDecimal close = snap.getLatestClose();
        if (close == null || close.signum() == 0) return Optional.empty();
        BigDecimal ratio = absHist.divide(close, 8, java.math.RoundingMode.HALF_UP);

        // Only flag tight histogram (just crossed) - within 0.05% of price
        if (ratio.compareTo(BigDecimal.valueOf(0.0005)) > 0) return Optional.empty();

        String dir = hist.signum() >= 0 ? "bullish_cross" : "bearish_cross";
        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM,
                "MACD histogram near zero — possible recent cross (%s)".formatted(dir),
                Map.of("histogram", hist, "macd", snap.getMacdValue(), "signal", snap.getMacdSignal(),
                        "direction", dir)
        ));
    }
}
