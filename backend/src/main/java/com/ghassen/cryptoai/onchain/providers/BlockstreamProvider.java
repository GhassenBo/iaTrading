package com.ghassen.cryptoai.onchain.providers;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlockstreamProvider implements OnchainProvider {

    private static final BigDecimal SATS_PER_BTC = BigDecimal.valueOf(100_000_000L);

    private final WebClient genericWebClient;

    @Override
    public String name() { return "blockstream"; }

    @Override
    public String chain() { return "BTC"; }

    @Override
    public BigDecimal getBalance(String address) {
        try {
            JsonNode resp = genericWebClient.get()
                    .uri("https://blockstream.info/api/address/{addr}", address)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (resp == null) return null;

            JsonNode chainStats = resp.path("chain_stats");
            if (chainStats.isMissingNode()) return null;

            long fundedSum = chainStats.path("funded_txo_sum").asLong(0);
            long spentSum = chainStats.path("spent_txo_sum").asLong(0);
            long satoshis = fundedSum - spentSum;

            return BigDecimal.valueOf(satoshis).divide(SATS_PER_BTC, 8, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.warn("BlockstreamProvider.getBalance failed for {}: {}", address, e.getMessage());
            return null;
        }
    }
}
