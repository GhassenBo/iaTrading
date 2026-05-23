package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.onchain.OnchainContext;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class MempoolBuildupRule implements OpportunityRule {

    private static final int CONGESTION_THRESHOLD = 150_000;

    @Override
    public String name() { return "MempoolBuildup"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (!ctx.getSymbol().startsWith("BTC")) return Optional.empty();

        OnchainContext onchain = ctx.getOnchainContext();
        if (onchain == null || onchain.getMempoolPendingCount() == null) return Optional.empty();

        int count = onchain.getMempoolPendingCount();
        if (count <= CONGESTION_THRESHOLD) return Optional.empty();

        String desc = String.format("Mempool congestion: %,d pending transactions (>150k threshold)", count);

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.LOW, desc,
                Map.of("pending_count", count, "threshold", CONGESTION_THRESHOLD)
        ));
    }
}
