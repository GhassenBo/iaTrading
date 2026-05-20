package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "position_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "position_id", nullable = false)
    private Long positionId;

    @Column(nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant at;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private PositionEventType eventType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @PrePersist
    void onCreate() {
        if (at == null) at = Instant.now();
    }
}
