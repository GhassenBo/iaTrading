package com.ghassen.cryptoai.onchain.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tracked_wallet_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackedWalletEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id")
    private TrackedWallet wallet;

    @Column(nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant observedAt;

    @Column(precision = 30, scale = 8)
    private BigDecimal balanceBefore;

    @Column(precision = 30, scale = 8)
    private BigDecimal balanceAfter;

    @Column(precision = 30, scale = 8)
    private BigDecimal deltaNative;

    @Column(precision = 30, scale = 8)
    private BigDecimal deltaUsd;

    @Column(length = 128)
    private String relatedTxHash;
}
