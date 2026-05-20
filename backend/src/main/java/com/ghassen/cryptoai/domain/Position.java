package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "positions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Side side;

    @Column(name = "entry_price", nullable = false, precision = 20, scale = 8)
    private BigDecimal entryPrice;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal quantity;

    @Column(name = "entry_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant entryAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PositionStatus status;

    @Column(name = "exit_price", precision = 20, scale = 8)
    private BigDecimal exitPrice;

    @Column(name = "exit_at", columnDefinition = "TIMESTAMPTZ")
    private Instant exitAt;

    @Column(name = "stop_loss", precision = 20, scale = 8)
    private BigDecimal stopLoss;

    @Column(name = "take_profit", precision = 20, scale = 8)
    private BigDecimal takeProfit;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "created_via", nullable = false, length = 20)
    private CreatedVia createdVia;

    @Column(name = "created_at", columnDefinition = "TIMESTAMPTZ", insertable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (status == null) status = PositionStatus.OPEN;
        if (createdVia == null) createdVia = CreatedVia.WEB;
        if (entryAt == null) entryAt = Instant.now();
    }
}
