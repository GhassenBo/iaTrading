package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.onchain.OnchainContext;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.domain.OnchainMetric;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MinerOutflowSpikeRule implements OpportunityRule {

    private final OnchainMetricService metricService;

    @Override
    public String name() { return "MinerOutflowSpike"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (!ctx.getSymbol().startsWith("BTC")) return Optional.empty();

        OnchainContext onchain = ctx.getOnchainContext();
        if (onchain == null) return Optional.empty();

        BigDecimal minerOutflow = onchain.getMinerOutflow24h();
        if (minerOutflow == null || minerOutflow.compareTo(BigDecimal.ZERO) <= 0) return Optional.empty();

        Instant thirtyDaysAgo = Instant.now().minusSeconds(30L * 24 * 3600);
        List<OnchainMetric> history = metricService.getMetricSince("BTC", "miner_outflow_24h", thirtyDaysAgo);

        if (history.isEmpty()) return Optional.empty();

        BigDecimal avg = history.stream()
                .map(OnchainMetric::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(history.size()), 8, RoundingMode.HALF_UP);

        if (avg.compareTo(BigDecimal.ZERO) == 0) return Optional.empty();

        BigDecimal ratio = minerOutflow.divide(avg, 4, RoundingMode.HALF_UP);
        if (ratio.compareTo(BigDecimal.valueOf(2)) < 0) return Optional.empty();

        String desc = String.format("Miner outflow spike: %.2f BTC in 24h (%.1fx above 30d avg)",
                minerOutflow.doubleValue(), ratio.doubleValue());

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM, desc,
                Map.of("miner_outflow_24h_btc", minerOutflow, "avg_30d_btc", avg, "spike_ratio", ratio)
        ));
    }
}
