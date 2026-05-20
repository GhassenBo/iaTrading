package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.news.FundingRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetFundingRateTool implements AgentTool {

    private final FundingRateService fundingRateService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_funding_rate"; }

    @Override public String description() {
        return "Returns the current Binance perpetual funding rate for a symbol. Positive = longs pay shorts (long-heavy market).";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolOnly(); }

    @Override public String execute(JsonNode input) {
        String symbol = input.get("symbol").asText().toUpperCase();
        Optional<BigDecimal> rate = fundingRateService.refresh(symbol);
        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        if (rate.isPresent()) {
            BigDecimal r = rate.get();
            out.put("rate", r);
            out.put("ratePct", r.multiply(BigDecimal.valueOf(100)));
            String label;
            if (r.compareTo(BigDecimal.valueOf(0.0005)) > 0) label = "very hot (long crowded)";
            else if (r.compareTo(BigDecimal.valueOf(0.0001)) > 0) label = "warm";
            else if (r.compareTo(BigDecimal.valueOf(-0.0001)) < 0) label = "cold (short crowded)";
            else label = "neutral";
            out.put("interpretation", label);
        } else {
            out.put("error", "no rate available");
        }
        return out.toString();
    }
}
