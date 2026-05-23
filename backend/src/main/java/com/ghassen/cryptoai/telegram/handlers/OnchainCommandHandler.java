package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.onchain.OnchainContext;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OnchainCommandHandler implements CommandHandler {

    private final OnchainMetricService metricService;

    @Override
    public String command() { return "onchain"; }

    @Override
    public String help() { return "/onchain SYMBOL - Show on-chain summary for a symbol (e.g. BTCUSDT)"; }

    @Override
    public String handle(long chatId, String[] args) {
        String symbol = args.length > 0 ? args[0].toUpperCase() : "BTCUSDT";

        OnchainContext ctx = metricService.buildOnchainContext(symbol);
        if (ctx == null) {
            return "No on-chain data available yet for " + symbol + ". Schedulers may still be warming up.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("*On-chain summary for ").append(symbol).append("*\n\n");

        String chain = symbol.startsWith("BTC") ? "BTC" : "ETH";
        BigDecimal netflow1h = "BTC".equals(chain) ? ctx.getBtcNetflow1h() : ctx.getEthNetflow1h();
        BigDecimal netflow24h = "BTC".equals(chain) ? ctx.getBtcNetflow24h() : ctx.getEthNetflow24h();

        sb.append("*Exchange Netflow*\n");
        sb.append("1h: ").append(formatNative(netflow1h, chain)).append("\n");
        sb.append("24h: ").append(formatNative(netflow24h, chain)).append("\n\n");

        sb.append("*Stablecoin Supply Change (24h)*\n");
        sb.append("USDT: ").append(formatUsd(ctx.getUsdtSupplyChange24h())).append("\n");
        sb.append("USDC: ").append(formatUsd(ctx.getUsdcSupplyChange24h())).append("\n\n");

        List<WhaleTransaction> whales = ctx.getRecentWhales();
        if (whales != null && !whales.isEmpty()) {
            sb.append("*Top 3 Whale Movements (1h)*\n");
            whales.stream().limit(3).forEach(tx -> {
                sb.append("• ").append(tx.getCategory())
                        .append(": $").append(formatM(tx.getAmountUsd()))
                        .append("M (").append(tx.getFromLabel() != null ? tx.getFromLabel() : "?")
                        .append(" → ").append(tx.getToLabel() != null ? tx.getToLabel() : "?")
                        .append(")\n");
            });
        } else {
            sb.append("No significant whale movements in last 1h\n");
        }

        return sb.toString();
    }

    private String formatNative(BigDecimal val, String chain) {
        if (val == null) return "N/A";
        return String.format("%.2f %s", val.doubleValue(), chain);
    }

    private String formatUsd(BigDecimal val) {
        if (val == null) return "N/A";
        return String.format("$%.0fM", val.doubleValue() / 1_000_000);
    }

    private String formatM(BigDecimal val) {
        if (val == null) return "?";
        return String.format("%.0f", val.doubleValue() / 1_000_000);
    }
}
