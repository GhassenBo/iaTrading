package com.ghassen.cryptoai.news;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FundingRateService {

    private final WebClient binanceFuturesClient;
    private final Map<String, BigDecimal> cache = new ConcurrentHashMap<>();

    public Optional<BigDecimal> getFundingRate(String symbol) {
        BigDecimal cached = cache.get(symbol.toUpperCase());
        if (cached != null) return Optional.of(cached);
        return refresh(symbol);
    }

    public Optional<BigDecimal> refresh(String symbol) {
        try {
            JsonNode resp = binanceFuturesClient.get()
                    .uri(uri -> uri.path("/fapi/v1/premiumIndex")
                            .queryParam("symbol", symbol.toUpperCase()).build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            if (resp == null || !resp.has("lastFundingRate")) return Optional.empty();
            BigDecimal rate = new BigDecimal(resp.get("lastFundingRate").asText());
            cache.put(symbol.toUpperCase(), rate);
            return Optional.of(rate);
        } catch (Exception e) {
            log.warn("Failed to fetch funding rate for {}: {}", symbol, e.getMessage());
            return Optional.empty();
        }
    }
}
