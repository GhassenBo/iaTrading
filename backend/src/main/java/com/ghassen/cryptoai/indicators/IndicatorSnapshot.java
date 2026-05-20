package com.ghassen.cryptoai.indicators;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class IndicatorSnapshot {
    private String symbol;
    private String timeframe;
    private Instant time;

    private BigDecimal latestClose;
    private BigDecimal latestVolume;

    private BigDecimal rsi;
    private BigDecimal macdValue;
    private BigDecimal macdSignal;
    private BigDecimal macdHistogram;
    private BigDecimal bbUpper;
    private BigDecimal bbMiddle;
    private BigDecimal bbLower;
    private BigDecimal atr;
    private BigDecimal sma50;
    private BigDecimal sma200;
    private BigDecimal ema21;
    private BigDecimal avgVolume20;
    private BigDecimal relativeVolume;
    private Boolean goldenCross;
    private Boolean deathCross;

    private BigDecimal rsiPrev;
}
