package com.ghassen.cryptoai.onchain.schedulers;

import com.fasterxml.jackson.databind.JsonNode;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.providers.MempoolSpaceProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
@RequiredArgsConstructor
public class MempoolScheduler {

    private static final BigDecimal SATS_PER_BTC = BigDecimal.valueOf(100_000_000L);

    private final MempoolSpaceProvider mempoolProvider;
    private final OnchainMetricService metricService;

    @Scheduled(fixedDelayString = "${onchain.mempool-interval-ms:120000}", initialDelay = 30_000)
    public void pollMempool() {
        try {
            JsonNode stats = mempoolProvider.getMempoolStats();
            if (stats == null) return;

            int count = stats.path("count").asInt(0);
            long totalFeeSats = stats.path("total_fee").asLong(0);

            BigDecimal pendingValueBtc = BigDecimal.valueOf(totalFeeSats)
                    .divide(SATS_PER_BTC, 8, RoundingMode.HALF_UP);

            metricService.saveMetric("BTC", "mempool_pending_count", BigDecimal.valueOf(count));
            metricService.saveMetric("BTC", "mempool_pending_value_btc", pendingValueBtc);

            log.debug("Mempool: {} pending txs, {} BTC fees", count, pendingValueBtc);
        } catch (Exception e) {
            log.warn("MempoolScheduler failed: {}", e.getMessage());
        }
    }
}
