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
public class LargeExchangeOutflowRule implements OpportunityRule {

    private static final BigDecimal BTC_THRESHOLD = BigDecimal.valueOf(50_000_000);
    private static final BigDecimal ETH_THRESHOLD = BigDecimal.valueOf(20_000_000);

    @Override
    public String name() { return "LargeExchangeOutflow"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        OnchainContext onchain = ctx.getOnchainContext();
        if (onchain == null) return Optional.empty();

        boolean isBtc = ctx.getSymbol().startsWith("BTC");
        BigDecimal netflow = isBtc ? onchain.getBtcNetflow1h() : onchain.getEthNetflow1h();
        BigDecimal threshold = isBtc ? BTC_THRESHOLD : ETH_THRESHOLD;

        if (netflow == null || netflow.compareTo(threshold.negate()) >= 0) return Optional.empty();

        double amountM = netflow.abs().doubleValue() / 1_000_000;
        String desc = String.format("Large exchange outflow: %.1fM USD in 1h (potential supply removal, bullish)", amountM);

        return Optional.of(new OpportunitySignal(
                name(), SignalStrength.MEDIUM, desc,
                Map.of("netflow_1h_usd", netflow, "threshold_usd", threshold)
        ));
    }
}
