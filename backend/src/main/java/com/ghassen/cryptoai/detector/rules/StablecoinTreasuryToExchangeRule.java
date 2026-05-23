package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.onchain.OnchainContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Component
public class StablecoinTreasuryToExchangeRule implements OpportunityRule {

    private static final BigDecimal THRESHOLD = BigDecimal.valueOf(100_000_000);

    @Override
    public String name() { return "StablecoinTreasuryToExchange"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        OnchainContext onchain = ctx.getOnchainContext();
        if (onchain == null) return Optional.empty();

        BigDecimal stablecoinToExch = onchain.getStablecoinToExchanges24h();
        if (stablecoinToExch == null || stablecoinToExch.compareTo(THRESHOLD) <= 0) return Optional.empty();

        double amountM = stablecoinToExch.doubleValue() / 1_000_000;
        String desc = String.format("Stablecoin treasury to exchange: $%.0fM in 24h (potential buy pressure)", amountM);

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.HIGH, desc,
                Map.of("stablecoin_to_exchanges_24h_usd", stablecoinToExch, "threshold_usd", THRESHOLD)
        ));
    }
}
