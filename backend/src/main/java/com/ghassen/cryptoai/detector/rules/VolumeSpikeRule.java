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
public class VolumeSpikeRule implements OpportunityRule {

    private static final BigDecimal MEDIUM_RATIO = BigDecimal.valueOf(2.5);
    private static final BigDecimal HIGH_RATIO = BigDecimal.valueOf(4.0);

    @Override public String name() { return "VolumeSpike"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot snap = ctx.getIndicators().get("1h");
        if (snap == null || snap.getRelativeVolume() == null) return Optional.empty();
        BigDecimal rel = snap.getRelativeVolume();
        if (rel.compareTo(MEDIUM_RATIO) < 0) return Optional.empty();

        SignalStrength strength = rel.compareTo(HIGH_RATIO) >= 0
                ? SignalStrength.HIGH : SignalStrength.MEDIUM;

        return Optional.of(new OpportunitySignal(
                name(),
                strength,
                "Volume spike: %sx 20-period average".formatted(rel.toPlainString()),
                Map.of("relativeVolume", rel, "timeframe", "1h")
        ));
    }
}
