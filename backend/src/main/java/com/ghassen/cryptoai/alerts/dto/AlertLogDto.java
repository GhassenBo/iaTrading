package com.ghassen.cryptoai.alerts.dto;

import com.ghassen.cryptoai.domain.AlertLog;

import java.time.Instant;

public record AlertLogDto(
        Long id,
        Long opinionId,
        String level,
        String symbol,
        String title,
        String body,
        Instant sentAt,
        String channel,
        String status
) {
    public static AlertLogDto from(AlertLog a) {
        return new AlertLogDto(
                a.getId(), a.getOpinionId(),
                a.getLevel() != null ? a.getLevel().name() : null,
                a.getSymbol(), a.getTitle(), a.getBody(), a.getSentAt(),
                a.getChannel() != null ? a.getChannel().name() : null,
                a.getStatus() != null ? a.getStatus().name() : null
        );
    }
}
