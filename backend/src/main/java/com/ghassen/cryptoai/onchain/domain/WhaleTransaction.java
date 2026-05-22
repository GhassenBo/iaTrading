package com.ghassen.cryptoai.onchain.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "whale_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhaleTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 128)
    private String txHash;

    @Column(nullable = false, length = 20)
    private String chain;

    @Column(nullable = false, length = 10)
    private String symbol;

    @Column(nullable = false, precision = 30, scale = 8)
    private BigDecimal amountNative;

    @Column(nullable = false, precision = 30, scale = 8)
    private BigDecimal amountUsd;

    @Column(nullable = false, length = 128)
    private String fromAddress;

    @Column(nullable = false, length = 128)
    private String toAddress;

    @Column(length = 100)
    private String fromLabel;

    @Column(length = 100)
    private String toLabel;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant observedAt;
}
