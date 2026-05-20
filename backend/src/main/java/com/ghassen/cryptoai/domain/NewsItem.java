package com.ghassen.cryptoai.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "news_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String source;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT", unique = true)
    private String url;

    @Column(name = "published_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant publishedAt;

    @Column(name = "fetched_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private Instant fetchedAt;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private NewsSentiment sentiment;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String keywords;

    @Column(name = "raw_content", columnDefinition = "TEXT")
    private String rawContent;

    @PrePersist
    void onCreate() {
        if (fetchedAt == null) fetchedAt = Instant.now();
        if (keywords == null) keywords = "[]";
    }
}
