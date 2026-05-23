package com.ghassen.cryptoai.onchain.schedulers;

import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.providers.DefiLlamaProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class StablecoinSupplyScheduler {

    private final DefiLlamaProvider defiLlamaProvider;
    private final OnchainMetricService metricService;

    @Scheduled(fixedDelayString = "${onchain.stablecoin-interval-ms:900000}", initialDelay = 60_000)
    public void pollStablecoinSupply() {
        log.debug("StablecoinSupplyScheduler: polling");
        pollSupply("USDT", () -> defiLlamaProvider.getUsdtTotalSupply());
        pollSupply("USDC", () -> defiLlamaProvider.getUsdcTotalSupply());
    }

    private void pollSupply(String symbol, java.util.function.Supplier<BigDecimal> supplier) {
        try {
            BigDecimal supply = supplier.get();
            if (supply == null) return;

            metricService.saveMetric(symbol, "stablecoin_supply", supply);

            Optional<BigDecimal> prevOpt = metricService.getLatestMetric(symbol, "stablecoin_supply");
            prevOpt.ifPresent(prev -> {
                BigDecimal change24h = supply.subtract(prev);
                metricService.saveMetric(symbol, "stablecoin_supply_change_24h", change24h);
                log.info("Stablecoin {} supply: {} (change: {})", symbol, supply, change24h);
            });
        } catch (Exception e) {
            log.warn("StablecoinSupplyScheduler failed for {}: {}", symbol, e.getMessage());
        }
    }
}
