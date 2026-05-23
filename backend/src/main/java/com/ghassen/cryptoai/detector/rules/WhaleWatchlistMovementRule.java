package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.onchain.OnchainContext;
import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class WhaleWatchlistMovementRule implements OpportunityRule {

    private static final BigDecimal MIN_USD = BigDecimal.valueOf(5_000_000);
    private static final List<String> HIGH_SIGNAL_CATEGORIES = List.of(
            "stablecoin_treasury_out", "exchange_in"
    );

    @Override
    public String name() { return "WhaleWatchlistMovement"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        OnchainContext onchain = ctx.getOnchainContext();
        if (onchain == null || onchain.getRecentWhales() == null) return Optional.empty();

        List<WhaleTransaction> whales = onchain.getRecentWhales();
        List<WhaleTransaction> significant = whales.stream()
                .filter(tx -> tx.getAmountUsd().compareTo(MIN_USD) >= 0)
                .toList();

        if (significant.isEmpty()) return Optional.empty();

        boolean hasHighSignal = significant.stream()
                .anyMatch(tx -> HIGH_SIGNAL_CATEGORIES.contains(tx.getCategory()));

        SignalStrength strength = hasHighSignal ? SignalStrength.HIGH : SignalStrength.MEDIUM;
        WhaleTransaction largest = significant.stream()
                .max((a, b) -> a.getAmountUsd().compareTo(b.getAmountUsd()))
                .orElse(significant.get(0));

        double amountM = largest.getAmountUsd().doubleValue() / 1_000_000;
        String desc = String.format("Whale movement: %d significant tx(s) in 1h, largest $%.0fM (%s)",
                significant.size(), amountM, largest.getCategory());

        return Optional.of(new OpportunitySignal(
                name(), strength, desc,
                Map.of("count", significant.size(), "largest_usd", largest.getAmountUsd(),
                        "category", largest.getCategory())
        ));
    }
}
