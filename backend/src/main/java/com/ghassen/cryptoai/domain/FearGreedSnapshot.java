package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "fear_greed_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FearGreedSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fetched_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant fetchedAt;

    @Column(nullable = false)
    private Integer value;

    @Column(nullable = false, length = 50)
    private String label;

    @PrePersist
    void onCreate() {
        if (fetchedAt == null) fetchedAt = Instant.now();
    }
}
