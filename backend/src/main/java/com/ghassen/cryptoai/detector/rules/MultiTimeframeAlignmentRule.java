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
public class MultiTimeframeAlignmentRule implements OpportunityRule {

    private static final BigDecimal STRONG = BigDecimal.valueOf(60);
    private static final BigDecimal WEAK = BigDecimal.valueOf(40);

    @Override public String name() { return "MultiTimeframeAlignment"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot h1 = ctx.getIndicators().get("1h");
        IndicatorSnapshot h4 = ctx.getIndicators().get("4h");
        IndicatorSnapshot d1 = ctx.getIndicators().get("1d");
        if (h1 == null || h4 == null || d1 == null
                || h1.getRsi() == null || h4.getRsi() == null || d1.getRsi() == null) return Optional.empty();

        boolean allStrong = h1.getRsi().compareTo(STRONG) > 0
                && h4.getRsi().compareTo(STRONG) > 0
                && d1.getRsi().compareTo(STRONG) > 0;
        boolean allWeak = h1.getRsi().compareTo(WEAK) < 0
                && h4.getRsi().compareTo(WEAK) < 0
                && d1.getRsi().compareTo(WEAK) < 0;
        if (!allStrong && !allWeak) return Optional.empty();

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM,
                allStrong ? "RSI aligned bullish across 1h/4h/1d" : "RSI aligned bearish across 1h/4h/1d",
                Map.of("rsi1h", h1.getRsi(), "rsi4h", h4.getRsi(), "rsi1d", d1.getRsi(),
                        "direction", allStrong ? "bullish" : "bearish")
        ));
    }
}
