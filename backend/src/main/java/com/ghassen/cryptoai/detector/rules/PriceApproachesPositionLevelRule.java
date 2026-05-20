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
public class PriceApproachesPositionLevelRule implements OpportunityRule {

    private static final BigDecimal PROXIMITY_PCT = BigDecimal.valueOf(0.005);

    @Override public String name() { return "PriceApproachesPositionLevel"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (ctx.getCurrentPrice() == null || ctx.getCurrentPrice().signum() == 0) return Optional.empty();
        if (ctx.getOpenPositions() == null || ctx.getOpenPositions().isEmpty()) return Optional.empty();

        BigDecimal price = ctx.getCurrentPrice();
        for (Position p : ctx.getOpenPositions()) {
            BigDecimal stop = p.getStopLoss();
            BigDecimal target = p.getTakeProfit();
            if (stop != null && withinPct(price, stop, PROXIMITY_PCT)) {
                Map<String, Object> details = new HashMap<>();
                details.put("positionId", p.getId());
                details.put("level", "stop_loss");
                details.put("levelPrice", stop);
                details.put("currentPrice", price);
                details.put("distancePct", distancePct(price, stop));
                return Optional.of(new OpportunitySignal(
                        name(), SignalStrength.HIGH,
                        "Price within 0.5%% of stop_loss for position #%d".formatted(p.getId()),
                        details
                ));
            }
            if (target != null && withinPct(price, target, PROXIMITY_PCT)) {
                Map<String, Object> details = new HashMap<>();
                details.put("positionId", p.getId());
                details.put("level", "take_profit");
                details.put("levelPrice", target);
                details.put("currentPrice", price);
                details.put("distancePct", distancePct(price, target));
                return Optional.of(new OpportunitySignal(
                        name(), SignalStrength.HIGH,
                        "Price within 0.5%% of take_profit for position #%d".formatted(p.getId()),
                        details
                ));
            }
        }
        return Optional.empty();
    }

    private boolean withinPct(BigDecimal a, BigDecimal b, BigDecimal pct) {
        if (b.signum() == 0) return false;
        return distancePct(a, b).compareTo(pct) <= 0;
    }

    private BigDecimal distancePct(BigDecimal a, BigDecimal b) {
        return a.subtract(b).abs().divide(b, 8, RoundingMode.HALF_UP);
    }
}
