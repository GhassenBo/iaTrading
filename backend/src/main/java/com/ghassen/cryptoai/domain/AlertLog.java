package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "alerts_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "opinion_id")
    private Long opinionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AlertLevel level;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "sent_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant sentAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AlertChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AlertStatus status;

    @PrePersist
    void onCreate() {
        if (sentAt == null) sentAt = Instant.now();
        if (status == null) status = AlertStatus.SENT;
    }
}
