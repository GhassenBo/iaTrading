package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class GetOrderbookSnapshotTool implements AgentTool {

    private final WebClient binanceRestWebClient;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_orderbook_snapshot"; }

    @Override public String description() {
        return "Returns orderbook bid/ask sums and imbalance for a symbol (depth 20).";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolOnly(); }

    @Override public String execute(JsonNode input) {
        try {
            String symbol = input.get("symbol").asText().toUpperCase();
            JsonNode resp = binanceRestWebClient.get()
                    .uri(u -> u.path("/api/v3/depth").queryParam("symbol", symbol)
                            .queryParam("limit", 20).build())
                    .retrieve().bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
            if (resp == null) return "{\"error\":\"no response\"}";

            BigDecimal bidSum = sumQty(resp.get("bids"));
            BigDecimal askSum = sumQty(resp.get("asks"));
            BigDecimal total = bidSum.add(askSum);
            BigDecimal imbalance = total.signum() > 0
                    ? bidSum.subtract(askSum).divide(total, 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            ObjectNode out = mapper.createObjectNode();
            out.put("symbol", symbol);
            out.put("bidSum", bidSum);
            out.put("askSum", askSum);
            out.put("imbalance", imbalance);
            out.put("interpretation", imbalance.compareTo(BigDecimal.valueOf(0.2)) > 0
                    ? "bid-heavy" : imbalance.compareTo(BigDecimal.valueOf(-0.2)) < 0
                    ? "ask-heavy" : "balanced");
            return out.toString();
        } catch (Exception e) {
            log.warn("orderbook failed: {}", e.getMessage());
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    private BigDecimal sumQty(JsonNode arr) {
        BigDecimal sum = BigDecimal.ZERO;
        if (arr == null || !arr.isArray()) return sum;
        for (JsonNode entry : arr) {
            if (entry.isArray() && entry.size() > 1) {
                sum = sum.add(new BigDecimal(entry.get(1).asText()));
            }
        }
        return sum;
    }
}
