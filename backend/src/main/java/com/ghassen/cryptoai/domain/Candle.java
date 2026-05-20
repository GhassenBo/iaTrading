package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "candles")
@IdClass(CandleId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candle {

    @Id
    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;

    @Id
    @Column(name = "timeframe", nullable = false, length = 10)
    private String timeframe;

    @Id
    @Column(name = "time", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant time;

    @Column(name = "open", nullable = false, precision = 20, scale = 8)
    private BigDecimal open;

    @Column(name = "high", nullable = false, precision = 20, scale = 8)
    private BigDecimal high;

    @Column(name = "low", nullable = false, precision = 20, scale = 8)
    private BigDecimal low;

    @Column(name = "close", nullable = false, precision = 20, scale = 8)
    private BigDecimal close;

    @Column(name = "volume", nullable = false, precision = 30, scale = 8)
    private BigDecimal volume;
}
