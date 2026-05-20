package com.ghassen.cryptoai.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.domain.AlertLevel;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageFormatter {

    private final ObjectMapper mapper;
    private final CandleService candleService;
    private final PositionService positionService;

    public String titleFor(Opinion o, AlertLevel level) {
        String icon = switch (level) {
            case ACTION -> "🚨 ACTION";
            case SIGNAL -> "🟢 SIGNAL";
            case INFO -> "ℹ️ INFO";
        };
        BigDecimal price = candleService.getLatestPrice(o.getSymbol());
        return "%s — %s — %s".formatted(icon, o.getSymbol(),
                price != null ? formatPrice(price) + " $" : "");
    }

    public String bodyFor(Opinion o, AlertLevel level) {
        StringBuilder sb = new StringBuilder();
        sb.append(titleFor(o, level)).append("\n\n");

        appendPositionAdvice(sb, o);
        appendEntryOpportunity(sb, o);

        sb.append("\nReasoning:\n").append(truncate(o.getReasoning(), 500));

        List<String> signals = parseList(o.getKeySignals());
        if (!signals.isEmpty()) {
            sb.append("\n\nKey signals:");
            for (String s : signals.subList(0, Math.min(signals.size(), 5))) {
                sb.append("\n • ").append(s);
            }
        }

        if (o.getInvalidationLevel() != null) {
            sb.append("\n\nInvalidation: ").append(formatPrice(o.getInvalidationLevel()));
        }

        List<BigDecimal> targets = parseNumList(o.getTargetZones());
        if (!targets.isEmpty()) {
            sb.append("\nTargets: ");
            for (int i = 0; i < targets.size(); i++) {
                if (i > 0) sb.append(" / ");
                sb.append(formatPrice(targets.get(i)));
            }
        }

        sb.append("\n\nDirection: ").append(o.getDirection())
                .append(" | Confidence: ").append(o.getConfidence())
                .append(" | Horizon: ").append(o.getHorizon());

        return sb.toString();
    }

    private void appendPositionAdvice(StringBuilder sb, Opinion o) {
        if (o.getPositionAdvice() == null || o.getPositionAdvice().isBlank()) return;
        try {
            JsonNode arr = mapper.readTree(o.getPositionAdvice());
            if (!arr.isArray() || arr.size() == 0) return;
            for (JsonNode item : arr) {
                long posId = item.path("position_id").asLong();
                Optional<PositionDto> dto = Optional.ofNullable(positionService.findDto(posId));
                String action = item.path("action").asText("hold").toUpperCase();
                String rationale = item.path("rationale").asText("");
                double confidence = item.path("confidence").asDouble(0);
                sb.append("Position #").append(posId);
                dto.ifPresent(d -> sb.append(" (").append(d.side()).append(" ")
                        .append(d.quantity()).append(" @ ").append(formatPrice(d.entryPrice()))
                        .append(d.unrealizedPnlPct() != null ? ", P&L " + d.unrealizedPnlPct() + "%" : "")
                        .append(")"));
                sb.append("\n  → ").append(action).append(" (conf ").append(confidence).append(")")
                        .append("\n  ").append(rationale).append("\n");
                if (item.has("suggested_stop") && !item.get("suggested_stop").isNull()) {
                    sb.append("  Suggested stop: ").append(item.get("suggested_stop").asText()).append("\n");
                }
                if (item.has("suggested_target") && !item.get("suggested_target").isNull()) {
                    sb.append("  Suggested target: ").append(item.get("suggested_target").asText()).append("\n");
                }
            }
        } catch (Exception e) {
            log.debug("Could not format position advice: {}", e.getMessage());
        }
    }

    private void appendEntryOpportunity(StringBuilder sb, Opinion o) {
        if (o.getEntryOpportunity() == null || o.getEntryOpportunity().isBlank()) return;
        try {
            JsonNode entry = mapper.readTree(o.getEntryOpportunity());
            if (entry.isNull()) return;
            String side = entry.path("side").asText("?").toUpperCase();
            double rr = entry.path("risk_reward").asDouble(0);
            double conf = entry.path("confidence").asDouble(0);
            sb.append("Entry opportunity: ").append(side).append(" — R/R ").append(rr)
                    .append(", confidence ").append(conf).append("\n");
            if (entry.has("entry_zone") && entry.get("entry_zone").isArray()) {
                JsonNode zone = entry.get("entry_zone");
                sb.append("  Zone: ");
                for (int i = 0; i < zone.size(); i++) {
                    if (i > 0) sb.append(" – ");
                    sb.append(zone.get(i).asText());
                }
                sb.append("\n");
            }
            if (entry.has("stop")) sb.append("  Stop: ").append(entry.get("stop").asText()).append("\n");
            if (entry.has("targets") && entry.get("targets").isArray()) {
                JsonNode t = entry.get("targets");
                sb.append("  Targets: ");
                for (int i = 0; i < t.size(); i++) {
                    if (i > 0) sb.append(" / ");
                    sb.append(t.get(i).asText());
                }
                sb.append("\n");
            }
            String rat = entry.path("rationale").asText("");
            if (!rat.isBlank()) sb.append("  ").append(rat).append("\n");
            sb.append("\n");
        } catch (Exception e) {
            log.debug("Could not format entry opportunity: {}", e.getMessage());
        }
    }

    public String formatPosition(PositionDto p) {
        StringBuilder sb = new StringBuilder();
        sb.append("#").append(p.id()).append(" ").append(p.symbol())
                .append(" ").append(p.side())
                .append("\n  Entry: ").append(formatPrice(p.entryPrice()))
                .append(" x ").append(p.quantity())
                .append("\n  Current: ").append(p.currentPrice() != null ? formatPrice(p.currentPrice()) : "?");
        if (p.unrealizedPnl() != null && p.unrealizedPnlPct() != null) {
            sb.append("\n  P&L: ").append(p.unrealizedPnl())
                    .append(" (").append(p.unrealizedPnlPct()).append("%)");
        }
        if (p.stopLoss() != null) sb.append("\n  Stop: ").append(p.stopLoss());
        if (p.takeProfit() != null) sb.append("\n  Target: ").append(p.takeProfit());
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private List<String> parseList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try { return mapper.readValue(json, List.class); }
        catch (Exception e) { return List.of(); }
    }

    @SuppressWarnings("unchecked")
    private List<BigDecimal> parseNumList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            List<Object> raw = mapper.readValue(json, List.class);
            return raw.stream().filter(o -> o != null)
                    .map(o -> new BigDecimal(o.toString()))
                    .toList();
        } catch (Exception e) { return List.of(); }
    }

    private String formatPrice(BigDecimal p) {
        if (p == null) return "?";
        if (p.compareTo(BigDecimal.valueOf(100)) >= 0) {
            return p.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
        }
        return p.toPlainString();
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
