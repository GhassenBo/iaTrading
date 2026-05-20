package com.ghassen.cryptoai.news.dto;

import java.time.Instant;
import java.util.List;

public record FearGreedDto(
        Integer value,
        String label,
        Instant fetchedAt,
        List<HistoryPoint> history
) {
    public record HistoryPoint(Instant at, Integer value, String label) {}
}
