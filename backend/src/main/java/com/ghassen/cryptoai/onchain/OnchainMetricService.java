package com.ghassen.cryptoai.onchain;

import com.ghassen.cryptoai.onchain.domain.OnchainMetric;
import com.ghassen.cryptoai.onchain.domain.OnchainMetricRepository;
import com.ghassen.cryptoai.onchain.domain.WhaleTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OnchainMetricService {

    private final OnchainMetricRepository metricRepo;
    private final WhaleTransactionRepository whaleTxRepo;

    @Transactional
    public void saveMetric(String symbol, String metric, BigDecimal value) {
        metricRepo.save(OnchainMetric.builder()
                .symbol(symbol)
                .metric(metric)
                .time(Instant.now())
                .value(value)
                .build());
    }

    public Optional<BigDecimal> getLatestMetric(String symbol, String metric) {
        return metricRepo.findTopBySymbolAndMetricOrderByTimeDesc(symbol, metric)
                .map(OnchainMetric::getValue);
    }

    public List<OnchainMetric> getMetricSince(String symbol, String metric, Instant since) {
        return metricRepo.findBySymbolAndMetricAndTimeAfterOrderByTimeAsc(symbol, metric, since);
    }

    public OnchainContext buildOnchainContext(String symbol) {
        try {
            String chain = symbol.startsWith("BTC") ? "BTC" : "ETH";
            String netflowSymbol = chain;

            Instant oneHourAgo = Instant.now().minusSeconds(3600);

            BigDecimal netflow1h = getLatestMetricOrNull(netflowSymbol, "exchange_netflow_1h");
            BigDecimal netflow24h = getLatestMetricOrNull(netflowSymbol, "exchange_netflow_24h");
            BigDecimal usdtChange24h = getLatestMetricOrNull("USDT", "stablecoin_supply_change_24h");
            BigDecimal usdcChange24h = getLatestMetricOrNull("USDC", "stablecoin_supply_change_24h");
            BigDecimal minerOutflow24h = getLatestMetricOrNull("BTC", "miner_outflow_24h");
            BigDecimal mempoolCount = getLatestMetricOrNull("BTC", "mempool_pending_count");
            BigDecimal mempoolValue = getLatestMetricOrNull("BTC", "mempool_pending_value_btc");
            BigDecimal stablecoinToExch = getLatestMetricOrNull(chain, "stablecoin_to_exchange_24h");

            return OnchainContext.builder()
                    .btcNetflow1h("BTC".equals(netflowSymbol) ? netflow1h : getLatestMetricOrNull("BTC", "exchange_netflow_1h"))
                    .btcNetflow24h("BTC".equals(netflowSymbol) ? netflow24h : getLatestMetricOrNull("BTC", "exchange_netflow_24h"))
                    .ethNetflow1h("ETH".equals(netflowSymbol) ? netflow1h : getLatestMetricOrNull("ETH", "exchange_netflow_1h"))
                    .ethNetflow24h("ETH".equals(netflowSymbol) ? netflow24h : getLatestMetricOrNull("ETH", "exchange_netflow_24h"))
                    .usdtSupplyChange24h(usdtChange24h)
                    .usdcSupplyChange24h(usdcChange24h)
                    .stablecoinToExchanges24h(stablecoinToExch)
                    .minerOutflow24h(minerOutflow24h)
                    .mempoolPendingCount(mempoolCount != null ? mempoolCount.intValue() : null)
                    .mempoolPendingValueBtc(mempoolValue)
                    .recentWhales(whaleTxRepo.findByObservedAtAfterOrderByObservedAtDesc(oneHourAgo))
                    .lastUpdated(Instant.now())
                    .build();
        } catch (Exception e) {
            log.warn("buildOnchainContext failed for {}: {}", symbol, e.getMessage());
            return null;
        }
    }

    private BigDecimal getLatestMetricOrNull(String symbol, String metric) {
        return getLatestMetric(symbol, metric).orElse(null);
    }
}
