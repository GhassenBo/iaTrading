package com.ghassen.cryptoai.alerts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.agent.OpinionRepository;
import com.ghassen.cryptoai.domain.AlertLevel;
import com.ghassen.cryptoai.domain.Direction;
import com.ghassen.cryptoai.domain.Opinion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertLevelDecider {

    private final OpinionRepository opinionRepository;
    private final ObjectMapper mapper;

    public AlertLevel decide(Opinion o) {
        AlertLevel suggested = o.getAlertLevel() != null ? o.getAlertLevel() : AlertLevel.INFO;
        AlertLevel computed = computeFromContent(o);
        AlertLevel max = max(suggested, computed);
        log.debug("Opinion {} level: suggested={} computed={} final={}",
                o.getId(), suggested, computed, max);
        return max;
    }

    private AlertLevel computeFromContent(Opinion o) {
        BigDecimal confidence = o.getConfidence();
        boolean reduceOrClose = anyAdviceMatches(o.getPositionAdvice(),
                List.of("reduce", "close"), BigDecimal.valueOf(0.7));
        boolean addAdvice = anyAdviceMatches(o.getPositionAdvice(),
                List.of("add"), BigDecimal.valueOf(0.65));

        if (reduceOrClose) return AlertLevel.ACTION;

        BigDecimal entryConfidence = entryOpportunityConfidence(o.getEntryOpportunity());
        if (entryConfidence != null && entryConfidence.compareTo(BigDecimal.valueOf(0.75)) >= 0) {
            return AlertLevel.ACTION;
        }

        // Direction flip vs last opinion
        boolean directionFlip = isDirectionFlip(o);
        if (directionFlip) return AlertLevel.SIGNAL;

        if (entryConfidence != null && entryConfidence.compareTo(BigDecimal.valueOf(0.55)) >= 0) {
            return AlertLevel.SIGNAL;
        }
        if (addAdvice) return AlertLevel.SIGNAL;

        return AlertLevel.INFO;
    }

    private boolean isDirectionFlip(Opinion o) {
        List<Opinion> previous = opinionRepository.findBySymbolOrderByCreatedAtDesc(
                o.getSymbol(), PageRequest.of(0, 2));
        if (previous.size() < 2) return false;
        Opinion prev = previous.get(1);
        Direction d = o.getDirection();
        Direction p = prev.getDirection();
        return (d == Direction.BULLISH && p == Direction.BEARISH)
                || (d == Direction.BEARISH && p == Direction.BULLISH);
    }

    private boolean anyAdviceMatches(String adviceJson, List<String> actions, BigDecimal minConfidence) {
        if (adviceJson == null || adviceJson.isBlank()) return false;
        try {
            JsonNode arr = mapper.readTree(adviceJson);
            if (!arr.isArray()) return false;
            for (JsonNode entry : arr) {
                String action = entry.path("action").asText("");
                BigDecimal conf = BigDecimal.valueOf(entry.path("confidence").asDouble(0));
                if (actions.contains(action.toLowerCase()) && conf.compareTo(minConfidence) >= 0) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.debug("Failed to parse advice JSON: {}", e.getMessage());
        }
        return false;
    }

    private BigDecimal entryOpportunityConfidence(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            JsonNode node = mapper.readTree(json);
            if (node.isNull()) return null;
            if (node.has("confidence")) {
                return BigDecimal.valueOf(node.get("confidence").asDouble(0));
            }
        } catch (Exception e) {
            log.debug("Failed to parse entry opportunity: {}", e.getMessage());
        }
        return null;
    }

    private AlertLevel max(AlertLevel a, AlertLevel b) {
        return a.ordinal() >= b.ordinal() ? a : b;
    }
}
