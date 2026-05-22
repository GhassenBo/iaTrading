package com.ghassen.cryptoai.onchain.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "onchain_metrics")
@IdClass(OnchainMetricId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnchainMetric {

    @Id
    @Column(nullable = false, length = 10)
    private String symbol;

    @Id
    @Column(nullable = false, length = 60)
    private String metric;

    @Id
    @Column(nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant time;

    @Column(nullable = false, precision = 30, scale = 8)
    private BigDecimal value;
}
