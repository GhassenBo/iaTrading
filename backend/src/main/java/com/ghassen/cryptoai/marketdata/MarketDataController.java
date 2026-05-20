package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MarketDataController {

    private final CandleService candleService;
    private final AppProperties props;

    @GetMapping("/candles")
    public List<CandleDto> getCandles(
            @RequestParam String symbol,
            @RequestParam(defaultValue = "15m") String timeframe,
            @RequestParam(defaultValue = "200") int limit) {
        return candleService.getRecentCandles(symbol.toUpperCase(), timeframe, limit)
                .stream().map(CandleDto::from).toList();
    }

    @GetMapping("/symbols")
    public List<String> getSymbols() {
        return props.getSymbols();
    }

    @GetMapping("/prices")
    public Map<String, BigDecimal> getPrices() {
        return candleService.getAllLatestPrices();
    }
}
