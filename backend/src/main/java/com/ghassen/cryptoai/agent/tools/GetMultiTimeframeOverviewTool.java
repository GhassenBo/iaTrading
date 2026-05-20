package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.indicators.IndicatorService;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class GetMultiTimeframeOverviewTool implements AgentTool {

    private final IndicatorService indicatorService;
    private final AppProperties props;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_multi_timeframe_overview"; }

    @Override public String description() {
        return "Returns a compact RSI/MACD trend overview across all timeframes (15m, 1h, 4h, 1d) for a symbol.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolOnly(); }

    @Override public String execute(JsonNode input) {
        String symbol = input.get("symbol").asText().toUpperCase();
        Map<String, IndicatorSnapshot> all = indicatorService.computeAllTimeframes(symbol, props.getTimeframes());
        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        ObjectNode tfs = out.putObject("timeframes");
        for (Map.Entry<String, IndicatorSnapshot> e : all.entrySet()) {
            IndicatorSnapshot s = e.getValue();
            ObjectNode tfNode = tfs.putObject(e.getKey());
            tfNode.put("close", s.getLatestClose());
            tfNode.put("rsi", s.getRsi());
            tfNode.put("macdHistogram", s.getMacdHistogram());
            tfNode.put("bbUpper", s.getBbUpper());
            tfNode.put("bbLower", s.getBbLower());
            tfNode.put("sma50", s.getSma50());
            tfNode.put("sma200", s.getSma200());
            tfNode.put("relativeVolume", s.getRelativeVolume());
        }
        return out.toString();
    }
}
