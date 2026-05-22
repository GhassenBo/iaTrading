package com.ghassen.cryptoai.onchain.providers;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefiLlamaProvider {

    private final WebClient genericWebClient;

    public JsonNode getStablecoinList() {
        try {
            return genericWebClient.get()
                    .uri("https://api.llama.fi/stablecoins")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
        } catch (Exception e) {
            log.warn("DefiLlamaProvider.getStablecoinList failed: {}", e.getMessage());
            return null;
        }
    }

    public JsonNode getStablecoinHistory(int id) {
        try {
            return genericWebClient.get()
                    .uri("https://api.llama.fi/stablecoin/{id}", id)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
        } catch (Exception e) {
            log.warn("DefiLlamaProvider.getStablecoinHistory failed for id={}: {}", id, e.getMessage());
            return null;
        }
    }

    public BigDecimal getUsdtTotalSupply() {
        return extractTotalCirculating(getStablecoinHistory(1));
    }

    public BigDecimal getUsdcTotalSupply() {
        return extractTotalCirculating(getStablecoinHistory(3));
    }

    private BigDecimal extractTotalCirculating(JsonNode data) {
        if (data == null) return null;
        try {
            JsonNode circulating = data.path("currentChainBalances");
            if (circulating.isMissingNode()) {
                JsonNode peggedUsd = data.path("peggedUSD");
                if (!peggedUsd.isMissingNode()) {
                    return peggedUsd.decimalValue();
                }
                return null;
            }
            BigDecimal total = BigDecimal.ZERO;
            for (JsonNode chain : circulating) {
                JsonNode peggedUsd = chain.path("peggedUSD");
                if (!peggedUsd.isMissingNode()) {
                    total = total.add(peggedUsd.decimalValue());
                }
            }
            return total;
        } catch (Exception e) {
            log.warn("DefiLlamaProvider.extractTotalCirculating failed: {}", e.getMessage());
            return null;
        }
    }
}
