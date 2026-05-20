package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.news.FearGreedService;
import com.ghassen.cryptoai.news.dto.FearGreedDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GetFearGreedTool implements AgentTool {

    private final FearGreedService fearGreedService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_fear_greed_index"; }

    @Override public String description() {
        return "Returns the current Crypto Fear & Greed Index (0-100, lower=fear, higher=greed) and the last 7 days history.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.noParams(); }

    @Override public String execute(JsonNode input) {
        FearGreedDto dto = fearGreedService.getCurrentWithHistory(7);
        ObjectNode out = mapper.createObjectNode();
        if (dto.value() == null) {
            out.put("error", "no data");
            return out.toString();
        }
        out.put("current", dto.value());
        out.put("label", dto.label());
        out.put("fetchedAt", dto.fetchedAt().toString());
        ArrayNode hist = out.putArray("history");
        for (FearGreedDto.HistoryPoint p : dto.history()) {
            ObjectNode h = hist.addObject();
            h.put("at", p.at().toString());
            h.put("value", p.value());
            h.put("label", p.label());
        }
        return out.toString();
    }
}
