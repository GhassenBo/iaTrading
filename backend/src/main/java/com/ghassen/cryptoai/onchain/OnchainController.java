package com.ghassen.cryptoai.onchain;

import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import com.ghassen.cryptoai.onchain.domain.WhaleTransactionRepository;
import com.ghassen.cryptoai.onchain.watchlist.TrackedWalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/onchain")
@RequiredArgsConstructor
public class OnchainController {

    private final TrackedWalletService walletService;
    private final WhaleTransactionRepository whaleTxRepo;
    private final OnchainMetricService metricService;

    @GetMapping("/watchlist")
    public List<TrackedWallet> getWatchlist() {
        return walletService.findActive();
    }

    @GetMapping("/flows")
    public Map<String, Object> getFlows(
            @RequestParam(defaultValue = "BTCUSDT") String symbol,
            @RequestParam(defaultValue = "24") int hours) {
        String chain = symbol.startsWith("BTC") ? "BTC" : "ETH";
        Optional<BigDecimal> netflow1h = metricService.getLatestMetric(chain, "exchange_netflow_1h");
        Optional<BigDecimal> netflow24h = metricService.getLatestMetric(chain, "exchange_netflow_24h");
        return Map.of(
                "symbol", symbol,
                "chain", chain,
                "hours", hours,
                "netflow_1h_native", netflow1h.orElse(BigDecimal.ZERO),
                "netflow_24h_native", netflow24h.orElse(BigDecimal.ZERO)
        );
    }

    @GetMapping("/whales")
    public List<WhaleTransaction> getWhales(
            @RequestParam(defaultValue = "24") int hours,
            @RequestParam(defaultValue = "5000000") long minUsd) {
        Instant since = Instant.now().minusSeconds((long) hours * 3600);
        return whaleTxRepo.findByObservedAtAfterOrderByObservedAtDesc(since).stream()
                .filter(tx -> tx.getAmountUsd().compareTo(BigDecimal.valueOf(minUsd)) >= 0)
                .toList();
    }

    @GetMapping("/mempool")
    public Map<String, Object> getMempool() {
        Optional<BigDecimal> count = metricService.getLatestMetric("BTC", "mempool_pending_count");
        Optional<BigDecimal> valueBtc = metricService.getLatestMetric("BTC", "mempool_pending_value_btc");
        return Map.of(
                "pending_count", count.map(BigDecimal::intValue).orElse(0),
                "pending_total_btc", valueBtc.orElse(BigDecimal.ZERO)
        );
    }

    @GetMapping("/stablecoin")
    public Map<String, Object> getStablecoin(@RequestParam(defaultValue = "24") int hours) {
        Optional<BigDecimal> usdtSupply = metricService.getLatestMetric("USDT", "stablecoin_supply");
        Optional<BigDecimal> usdcSupply = metricService.getLatestMetric("USDC", "stablecoin_supply");
        Optional<BigDecimal> usdtChange = metricService.getLatestMetric("USDT", "stablecoin_supply_change_24h");
        Optional<BigDecimal> usdcChange = metricService.getLatestMetric("USDC", "stablecoin_supply_change_24h");
        return Map.of(
                "hours", hours,
                "usdt_supply", usdtSupply.orElse(BigDecimal.ZERO),
                "usdc_supply", usdcSupply.orElse(BigDecimal.ZERO),
                "usdt_change_24h", usdtChange.orElse(BigDecimal.ZERO),
                "usdc_change_24h", usdcChange.orElse(BigDecimal.ZERO)
        );
    }
}
