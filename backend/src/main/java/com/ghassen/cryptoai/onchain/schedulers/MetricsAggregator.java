package com.ghassen.cryptoai.onchain.schedulers;

import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.domain.OnchainMetric;
import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.domain.TrackedWalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MetricsAggregator {

    private final TrackedWalletRepository walletRepo;
    private final OnchainMetricService metricService;
    private final CandleService candleService;

    private static final List<String> EXCHANGE_ENTITIES = List.of(
            "binance", "coinbase", "kraken", "okx", "bybit", "bitfinex"
    );

    @Scheduled(fixedDelayString = "${onchain.wallet-poll-interval-ms:300000}", initialDelay = 150_000)
    public void aggregate() {
        log.debug("MetricsAggregator: running aggregation");
        List<TrackedWallet> activeWallets = walletRepo.findByActiveTrue();

        BigDecimal btcPrice = candleService.getLatestPrice("BTCUSDT");
        BigDecimal ethPrice = candleService.getLatestPrice("ETHUSDT");

        aggregateExchangeBalances(activeWallets, "BTC", btcPrice);
        aggregateExchangeBalances(activeWallets, "ETH", ethPrice);

        computeNetflows("BTC");
        computeNetflows("ETH");
    }

    private void aggregateExchangeBalances(List<TrackedWallet> wallets, String chain, BigDecimal price) {
        Map<String, BigDecimal> balancesByEntity = wallets.stream()
                .filter(w -> chain.equals(w.getChain())
                        && w.getLastBalance() != null
                        && EXCHANGE_ENTITIES.contains(w.getEntity()))
                .collect(Collectors.groupingBy(
                        TrackedWallet::getEntity,
                        Collectors.reducing(BigDecimal.ZERO, TrackedWallet::getLastBalance, BigDecimal::add)
                ));

        BigDecimal totalBalance = balancesByEntity.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (price != null && totalBalance.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalUsd = totalBalance.multiply(price);
            metricService.saveMetric(chain, "exchange_balance_total_usd", totalUsd);
        }
        metricService.saveMetric(chain, "exchange_balance_total_native", totalBalance);
    }

    private void computeNetflows(String chain) {
        try {
            Instant now = Instant.now();
            Instant fiveMinAgo = now.minusSeconds(300);
            Instant oneHourAgo = now.minusSeconds(3600);
            Instant twentyFourHoursAgo = now.minusSeconds(86400);

            BigDecimal currentBalance = metricService.getLatestMetric(chain, "exchange_balance_total_native")
                    .orElse(null);
            if (currentBalance == null) return;

            List<OnchainMetric> last5m = metricService.getMetricSince(chain, "exchange_balance_total_native", fiveMinAgo);
            if (!last5m.isEmpty()) {
                BigDecimal prev5m = last5m.get(0).getValue();
                BigDecimal netflow5m = currentBalance.subtract(prev5m);
                metricService.saveMetric(chain, "exchange_netflow_5m", netflow5m);
            }

            List<OnchainMetric> netflow5mHistory1h = metricService.getMetricSince(chain, "exchange_netflow_5m", oneHourAgo);
            if (!netflow5mHistory1h.isEmpty()) {
                BigDecimal netflow1h = netflow5mHistory1h.stream()
                        .map(OnchainMetric::getValue)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                metricService.saveMetric(chain, "exchange_netflow_1h", netflow1h);
            }

            List<OnchainMetric> netflow5mHistory24h = metricService.getMetricSince(chain, "exchange_netflow_5m", twentyFourHoursAgo);
            if (!netflow5mHistory24h.isEmpty()) {
                BigDecimal netflow24h = netflow5mHistory24h.stream()
                        .map(OnchainMetric::getValue)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                metricService.saveMetric(chain, "exchange_netflow_24h", netflow24h);
            }
        } catch (Exception e) {
            log.warn("MetricsAggregator.computeNetflows failed for {}: {}", chain, e.getMessage());
        }
    }
}
