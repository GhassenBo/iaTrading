package com.ghassen.cryptoai.agent.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.domain.Opinion;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

public record OpinionDto(
        Long id,
        String symbol,
        Instant createdAt,
        String direction,
        BigDecimal confidence,
        String horizon,
        List<String> keySignals,
        BigDecimal invalidationLevel,
        List<BigDecimal> targetZones,
        List<String> riskFlags,
        String reasoning,
        JsonNode positionAdvice,
        JsonNode entryOpportunity,
        String trigger,
        String triggerReason,
        String alertLevel
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @SuppressWarnings("unchecked")
    public static OpinionDto from(Opinion o) {
        List<String> ks = parseList(o.getKeySignals());
        List<String> rf = parseList(o.getRiskFlags());
        List<BigDecimal> tz = parseNumList(o.getTargetZones());
        JsonNode advice = parseTree(o.getPositionAdvice());
        JsonNode entry = parseTree(o.getEntryOpportunity());

        return new OpinionDto(
                o.getId(), o.getSymbol(), o.getCreatedAt(),
                o.getDirection() != null ? o.getDirection().name() : null,
                o.getConfidence(),
                o.getHorizon() != null ? o.getHorizon().name() : null,
                ks, o.getInvalidationLevel(), tz, rf,
                o.getReasoning(), advice, entry,
                o.getTrigger() != null ? o.getTrigger().name() : null,
                o.getTriggerReason(),
                o.getAlertLevel() != null ? o.getAlertLevel().name() : null
        );
    }

    private static List<String> parseList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try { return MAPPER.readValue(json, List.class); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    @SuppressWarnings("unchecked")
    private static List<BigDecimal> parseNumList(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            List<Object> raw = MAPPER.readValue(json, List.class);
            return raw.stream().filter(o -> o != null)
                    .map(o -> new BigDecimal(o.toString()))
                    .toList();
        } catch (Exception e) { return Collections.emptyList(); }
    }

    private static JsonNode parseTree(String json) {
        if (json == null || json.isBlank()) return null;
        try { return MAPPER.readTree(json); }
        catch (Exception e) { return null; }
    }
}
