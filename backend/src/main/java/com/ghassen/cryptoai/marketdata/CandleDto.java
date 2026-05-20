package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.domain.Candle;

import java.math.BigDecimal;
import java.time.Instant;

public record CandleDto(
        String symbol,
        String timeframe,
        Instant time,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close,
        BigDecimal volume
) {
    public static CandleDto from(Candle c) {
        return new CandleDto(c.getSymbol(), c.getTimeframe(), c.getTime(),
                c.getOpen(), c.getHigh(), c.getLow(), c.getClose(), c.getVolume());
    }
}
