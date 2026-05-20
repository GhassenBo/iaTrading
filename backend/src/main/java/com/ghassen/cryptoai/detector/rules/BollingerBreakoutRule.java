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
public class BollingerBreakoutRule implements OpportunityRule {

    @Override public String name() { return "BollingerBreakout"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot snap = ctx.getIndicators().get("1h");
        if (snap == null || snap.getBbUpper() == null || snap.getBbLower() == null
                || snap.getLatestClose() == null || snap.getRelativeVolume() == null) return Optional.empty();

        BigDecimal close = snap.getLatestClose();
        boolean breakoutUp = close.compareTo(snap.getBbUpper()) > 0;
        boolean breakoutDown = close.compareTo(snap.getBbLower()) < 0;
        boolean volConfirmation = snap.getRelativeVolume().compareTo(BigDecimal.ONE) > 0;

        if (!(breakoutUp || breakoutDown) || !volConfirmation) return Optional.empty();

        String desc = breakoutUp
                ? "Close above upper Bollinger band on volume (%s vs upper %s)".formatted(close, snap.getBbUpper())
                : "Close below lower Bollinger band on volume (%s vs lower %s)".formatted(close, snap.getBbLower());

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM, desc,
                Map.of("close", close, "bbUpper", snap.getBbUpper(), "bbLower", snap.getBbLower(),
                        "direction", breakoutUp ? "bullish" : "bearish")
        ));
    }
}
