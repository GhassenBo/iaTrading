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
public class RsiExtremeRule implements OpportunityRule {

    private static final BigDecimal OVERBOUGHT = BigDecimal.valueOf(75);
    private static final BigDecimal OVERSOLD = BigDecimal.valueOf(25);

    @Override public String name() { return "RsiExtreme"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        IndicatorSnapshot snap = ctx.getIndicators().get("1h");
        if (snap == null || snap.getRsi() == null) return Optional.empty();
        BigDecimal rsi = snap.getRsi();
        BigDecimal prev = snap.getRsiPrev();
        if (prev == null) return Optional.empty();

        boolean overboughtTurning = rsi.compareTo(OVERBOUGHT) > 0 && rsi.compareTo(prev) < 0;
        boolean oversoldTurning = rsi.compareTo(OVERSOLD) < 0 && rsi.compareTo(prev) > 0;
        if (!overboughtTurning && !oversoldTurning) return Optional.empty();

        String desc = overboughtTurning
                ? "RSI 1h overbought (%s) and rolling over".formatted(rsi.toPlainString())
                : "RSI 1h oversold (%s) and turning up".formatted(rsi.toPlainString());

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM, desc,
                Map.of("rsi", rsi, "rsiPrev", prev,
                        "direction", overboughtTurning ? "bearish_reversal" : "bullish_reversal")
        ));
    }
}
