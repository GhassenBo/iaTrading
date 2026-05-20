package com.ghassen.cryptoai.news.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.domain.NewsItem;

import java.time.Instant;
import java.util.List;

public record NewsItemDto(
        Long id,
        String source,
        String title,
        String url,
        Instant publishedAt,
        String summary,
        String sentiment,
        List<String> keywords
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @SuppressWarnings("unchecked")
    public static NewsItemDto from(NewsItem n) {
        List<String> kws = List.of();
        try {
            if (n.getKeywords() != null && !n.getKeywords().isBlank()) {
                kws = MAPPER.readValue(n.getKeywords(), List.class);
            }
        } catch (Exception ignored) {}
        return new NewsItemDto(
                n.getId(), n.getSource(), n.getTitle(), n.getUrl(),
                n.getPublishedAt(), n.getSummary(),
                n.getSentiment() != null ? n.getSentiment().name() : null,
                kws
        );
    }
}
