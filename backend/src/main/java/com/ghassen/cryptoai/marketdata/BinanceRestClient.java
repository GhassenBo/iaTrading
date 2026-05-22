package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.domain.Candle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BinanceRestClient {

    private final WebClient binanceRestWebClient;

    /**
     * Fetch historical klines from Binance REST.
     * Response is a list of arrays: [openTime, open, high, low, close, volume, closeTime, ...]
     */
    public List<Candle> fetchKlines(String symbol, String timeframe, int limit) {
        try {
            List<List<Object>> raw = binanceRestWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v3/klines")
                            .queryParam("symbol", symbol.toUpperCase())
                            .queryParam("interval", timeframe)
                            .queryParam("limit", Math.min(limit, 1000))
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<List<Object>>>() {})
                    .timeout(Duration.ofSeconds(15))
                    .block();

            if (raw == null) return List.of();

            return raw.stream().map(arr -> {
                long openTimeMs = ((Number) arr.get(0)).longValue();
                return Candle.builder()
                        .symbol(symbol.toUpperCase())
                        .timeframe(timeframe)
                        .time(Instant.ofEpochMilli(openTimeMs))
                        .open(new BigDecimal(arr.get(1).toString()))
                        .high(new BigDecimal(arr.get(2).toString()))
                        .low(new BigDecimal(arr.get(3).toString()))
                        .close(new BigDecimal(arr.get(4).toString()))
                        .volume(new BigDecimal(arr.get(5).toString()))
                        .build();
            }).toList();
        } catch (Exception e) {
            log.error("Failed to fetch klines for {} {}: {}", symbol, timeframe, e.getMessage());
            return List.of();
        }
    }
}
