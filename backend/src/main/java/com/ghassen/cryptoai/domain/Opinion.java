package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "opinions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Opinion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Direction direction;

    @Column(nullable = false, precision = 4, scale = 3)
    private BigDecimal confidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Horizon horizon;

    @Column(name = "key_signals", nullable = false, columnDefinition = "TEXT")
    private String keySignals;

    @Column(name = "invalidation_level", precision = 20, scale = 8)
    private BigDecimal invalidationLevel;

    @Column(name = "target_zones", nullable = false, columnDefinition = "TEXT")
    private String targetZones;

    @Column(name = "risk_flags", nullable = false, columnDefinition = "TEXT")
    private String riskFlags;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "position_advice", nullable = false, columnDefinition = "TEXT")
    private String positionAdvice;

    @Column(name = "entry_opportunity", columnDefinition = "TEXT")
    private String entryOpportunity;

    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_type", nullable = false, length = 30)
    private OpinionTrigger trigger;

    @Column(name = "trigger_reason", columnDefinition = "TEXT")
    private String triggerReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "alert_level", nullable = false, length = 10)
    private AlertLevel alertLevel;

    @Column(name = "tool_calls", columnDefinition = "TEXT")
    private String toolCalls;

    @Column(name = "raw_llm_response", columnDefinition = "TEXT")
    private String rawLlmResponse;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (keySignals == null) keySignals = "[]";
        if (targetZones == null) targetZones = "[]";
        if (riskFlags == null) riskFlags = "[]";
        if (positionAdvice == null) positionAdvice = "[]";
        if (trigger == null) trigger = OpinionTrigger.SCHEDULED;
        if (alertLevel == null) alertLevel = AlertLevel.INFO;
    }
}
