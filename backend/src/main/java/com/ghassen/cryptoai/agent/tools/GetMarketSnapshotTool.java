package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.domain.Candle;
import com.ghassen.cryptoai.marketdata.CandleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetMarketSnapshotTool implements AgentTool {

    private final CandleService candleService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_market_snapshot"; }

    @Override public String description() {
        return "Returns current price plus 24h, 7d and 1h percentage changes for the symbol.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolOnly(); }

    @Override public String execute(JsonNode input) {
        try {
            String symbol = input.get("symbol").asText().toUpperCase();
            BigDecimal price = candleService.getLatestPrice(symbol);

            ObjectNode out = mapper.createObjectNode();
            out.put("symbol", symbol);
            out.put("price", price);
            out.put("change1h", changeOver(symbol, "1h", 1));
            out.put("change24h", changeOver(symbol, "1h", 24));
            out.put("change7d", changeOver(symbol, "1d", 7));
            return out.toString();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    private BigDecimal changeOver(String symbol, String tf, int bars) {
        List<Candle> candles = candleService.getRecentCandles(symbol, tf, bars + 1);
        if (candles.size() < bars + 1) return null;
        BigDecimal then = candles.get(0).getClose();
        BigDecimal now = candles.get(candles.size() - 1).getClose();
        if (then.signum() == 0) return null;
        return now.divide(then, 8, RoundingMode.HALF_UP)
                .subtract(BigDecimal.ONE)
                .multiply(BigDecimal.valueOf(100))
                .setScale(3, RoundingMode.HALF_UP);
    }
}
