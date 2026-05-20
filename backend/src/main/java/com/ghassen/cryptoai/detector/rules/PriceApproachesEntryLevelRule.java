package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.domain.Position;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class PriceApproachesEntryLevelRule implements OpportunityRule {

    private static final BigDecimal PROXIMITY_PCT = BigDecimal.valueOf(0.003);

    @Override public String name() { return "PriceApproachesEntryLevel"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (ctx.getCurrentPrice() == null || ctx.getCurrentPrice().signum() == 0) return Optional.empty();
        if (ctx.getOpenPositions() == null || ctx.getOpenPositions().isEmpty()) return Optional.empty();

        BigDecimal price = ctx.getCurrentPrice();
        for (Position p : ctx.getOpenPositions()) {
            BigDecimal entry = p.getEntryPrice();
            if (entry == null || entry.signum() == 0) continue;
            BigDecimal dist = price.subtract(entry).abs().divide(entry, 8, RoundingMode.HALF_UP);
            if (dist.compareTo(PROXIMITY_PCT) > 0) continue;

            Map<String, Object> details = new HashMap<>();
            details.put("positionId", p.getId());
            details.put("entryPrice", entry);
            details.put("currentPrice", price);
            details.put("distancePct", dist);
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.MEDIUM,
                    "Price within 0.3%% of entry for position #%d (scale-in/out zone)".formatted(p.getId()),
                    details
            ));
        }
        return Optional.empty();
    }
}
