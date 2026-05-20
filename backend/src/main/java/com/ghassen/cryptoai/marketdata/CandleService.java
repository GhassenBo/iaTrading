package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.domain.Candle;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandleService {

    private final CandleRepository candleRepository;
    private final BinanceRestClient restClient;
    private final AppProperties props;

    private final Map<String, BigDecimal> latestPrices = new ConcurrentHashMap<>();

    @PostConstruct
    @Async
    public void backfillOnStart() {
        log.info("Starting backfill for {} symbols x {} timeframes",
                props.getSymbols().size(), props.getTimeframes().size());
        for (String symbol : props.getSymbols()) {
            for (String tf : props.getTimeframes()) {
                try {
                    List<Candle> klines = restClient.fetchKlines(symbol, tf, 500);
                    if (klines.isEmpty()) continue;
                    candleRepository.saveAll(klines);
                    Candle last = klines.get(klines.size() - 1);
                    latestPrices.put(symbol, last.getClose());
                    log.info("Backfilled {} {} candles for {}", klines.size(), tf, symbol);
                } catch (Exception e) {
                    log.error("Backfill failed for {} {}: {}", symbol, tf, e.getMessage());
                }
            }
        }
        log.info("Backfill complete");
    }

    @Transactional
    public void persist(Candle candle) {
        try {
            candleRepository.save(candle);
            latestPrices.put(candle.getSymbol(), candle.getClose());
        } catch (Exception e) {
            log.warn("Persist candle failed: {}", e.getMessage());
        }
    }

    public List<Candle> getRecentCandles(String symbol, String timeframe, int limit) {
        return candleRepository.findBySymbolAndTimeframeOrderByTimeDesc(
                symbol, timeframe, PageRequest.of(0, limit)
        ).stream().sorted((a, b) -> a.getTime().compareTo(b.getTime())).toList();
    }

    public BigDecimal getLatestPrice(String symbol) {
        BigDecimal cached = latestPrices.get(symbol);
        if (cached != null) return cached;
        return candleRepository.findTopBySymbolAndTimeframeOrderByTimeDesc(symbol, "15m")
                .map(c -> { latestPrices.put(symbol, c.getClose()); return c.getClose(); })
                .orElse(BigDecimal.ZERO);
    }

    public Map<String, BigDecimal> getAllLatestPrices() {
        Map<String, BigDecimal> result = new HashMap<>();
        for (String s : props.getSymbols()) {
            result.put(s, getLatestPrice(s));
        }
        return result;
    }
}
