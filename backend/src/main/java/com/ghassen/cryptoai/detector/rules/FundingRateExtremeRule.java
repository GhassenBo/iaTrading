package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Component
public class FundingRateExtremeRule implements OpportunityRule {

    private static final BigDecimal HOT = BigDecimal.valueOf(0.0005);
    private static final BigDecimal COLD = BigDecimal.valueOf(-0.0002);

    @Override public String name() { return "FundingRateExtreme"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (ctx.getFundingRate() == null) return Optional.empty();
        BigDecimal rate = ctx.getFundingRate();
        if (rate.compareTo(HOT) > 0) {
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.LOW,
                    "Funding rate hot (%s) — long-crowded".formatted(rate.toPlainString()),
                    Map.of("rate", rate, "interpretation", "long-crowded")
            ));
        }
        if (rate.compareTo(COLD) < 0) {
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.LOW,
                    "Funding rate cold (%s) — short-crowded".formatted(rate.toPlainString()),
                    Map.of("rate", rate, "interpretation", "short-crowded")
            ));
        }
        return Optional.empty();
    }
}
