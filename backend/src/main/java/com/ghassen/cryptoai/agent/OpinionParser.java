package com.ghassen.cryptoai.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.ghassen.cryptoai.domain.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the JSON response from the agent LLM into an Opinion entity (unpersisted).
 * Tolerant to markdown fences and minor JSON sloppiness.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OpinionParser {

    private final ObjectMapper mapper;

    private static final Pattern FENCE = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```", Pattern.MULTILINE);

    public Opinion parse(String rawText, String symbol, OpinionTrigger trigger, String triggerReason) {
        String cleaned = stripFences(rawText.trim());
        JsonNode root;
        try {
            root = mapper.readTree(cleaned);
        } catch (Exception e) {
            log.warn("First parse failed, attempting to extract JSON object: {}", e.getMessage());
            cleaned = extractFirstJsonObject(cleaned);
            try {
                root = mapper.readTree(cleaned);
            } catch (Exception e2) {
                throw new RuntimeException("LLM response is not valid JSON: " + e2.getMessage());
            }
        }

        Opinion o = new Opinion();
        o.setSymbol(root.path("symbol").asText(symbol));
        o.setDirection(Direction.fromString(root.path("direction").asText("neutral")));
        o.setConfidence(BigDecimal.valueOf(clamp(root.path("confidence").asDouble(0.5), 0.0, 1.0)));
        o.setHorizon(Horizon.fromString(root.path("horizon").asText("swing")));
        o.setKeySignals(toJsonString(root.get("key_signals"), "[]"));
        if (root.has("invalidation_level") && !root.get("invalidation_level").isNull()) {
            try {
                o.setInvalidationLevel(new BigDecimal(root.get("invalidation_level").asText()));
            } catch (Exception ignored) {}
        }
        o.setTargetZones(toJsonString(root.get("target_zones"), "[]"));
        o.setRiskFlags(toJsonString(root.get("risk_flags"), "[]"));
        o.setReasoning(root.path("reasoning").asText(""));
        o.setPositionAdvice(toJsonString(root.get("position_advice"), "[]"));
        if (root.has("entry_opportunity") && !root.get("entry_opportunity").isNull()) {
            o.setEntryOpportunity(root.get("entry_opportunity").toString());
        }
        o.setAlertLevel(AlertLevel.fromString(root.path("alert_level").asText("info")));
        o.setTrigger(trigger);
        o.setTriggerReason(triggerReason);
        o.setRawLlmResponse(rawText.length() > 30000 ? rawText.substring(0, 30000) : rawText);
        return o;
    }

    private String stripFences(String text) {
        Matcher m = FENCE.matcher(text);
        if (m.find()) return m.group(1).trim();
        return text;
    }

    private String extractFirstJsonObject(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) return text.substring(start, end + 1);
        return text;
    }

    private String toJsonString(JsonNode node, String fallback) {
        if (node == null || node.isNull()) return fallback;
        if (node.isArray()) return node.toString();
        // Sometimes the model returns a string-encoded JSON
        if (node.isTextual()) {
            try {
                JsonNode reparsed = mapper.readTree(node.asText());
                if (reparsed.isArray()) return reparsed.toString();
            } catch (Exception ignored) {}
            ArrayNode arr = mapper.createArrayNode().add(node.asText());
            return arr.toString();
        }
        return node.toString();
    }

    private double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
