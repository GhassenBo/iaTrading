package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.indicators.IndicatorService;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetIndicatorsTool implements AgentTool {

    private final IndicatorService indicatorService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_indicators"; }

    @Override public String description() {
        return "Returns RSI, MACD, Bollinger Bands, ATR, SMA50, SMA200, EMA21, relative volume and golden/death cross signals for a symbol/timeframe.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolAndTimeframe(); }

    @Override public String execute(JsonNode input) {
        try {
            String symbol = input.get("symbol").asText().toUpperCase();
            String tf = input.get("timeframe").asText();
            IndicatorSnapshot snap = indicatorService.compute(symbol, tf);
            if (snap == null) return "{\"error\":\"not enough data\"}";
            return mapper.writeValueAsString(snap);
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
