package com.ghassen.cryptoai.onchain.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tracked_wallets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackedWallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String address;

    @Column(nullable = false, length = 20)
    private String chain;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(nullable = false, length = 60)
    private String entity;

    @Column(nullable = false, length = 30)
    private String category;

    @Column(precision = 30, scale = 8)
    private BigDecimal lastBalance;

    @Column(columnDefinition = "TIMESTAMPTZ")
    private Instant lastCheckedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
