package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.domain.Candle;
import com.ghassen.cryptoai.marketdata.CandleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetRecentCandlesTool implements AgentTool {

    private final CandleService candleService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_recent_candles"; }

    @Override public String description() {
        return "Returns the N most recent OHLCV candles for a symbol/timeframe. Limit defaults to 30, max 50.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.recentCandles(); }

    @Override public String execute(JsonNode input) {
        String symbol = input.get("symbol").asText().toUpperCase();
        String tf = input.get("timeframe").asText();
        int limit = input.has("limit") ? Math.min(input.get("limit").asInt(), 50) : 30;
        List<Candle> candles = candleService.getRecentCandles(symbol, tf, limit);
        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        out.put("timeframe", tf);
        ArrayNode arr = out.putArray("candles");
        for (Candle c : candles) {
            ObjectNode n = arr.addObject();
            n.put("t", c.getTime().toString());
            n.put("o", c.getOpen());
            n.put("h", c.getHigh());
            n.put("l", c.getLow());
            n.put("c", c.getClose());
            n.put("v", c.getVolume());
        }
        return out.toString();
    }
}
