package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.agent.OpinionRepository;
import com.ghassen.cryptoai.domain.Opinion;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPreviousOpinionsTool implements AgentTool {

    private final OpinionRepository opinionRepository;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_previous_opinions"; }

    @Override public String description() {
        return "Returns the N most recent prior opinions on a symbol with their direction, confidence, key signals, and timestamp.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.previousOpinions(); }

    @Override public String execute(JsonNode input) {
        String symbol = input.get("symbol").asText().toUpperCase();
        int limit = input.has("limit") ? input.get("limit").asInt() : 5;
        List<Opinion> opinions = opinionRepository.findBySymbolOrderByCreatedAtDesc(
                symbol, PageRequest.of(0, limit));

        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        ArrayNode arr = out.putArray("opinions");
        for (Opinion o : opinions) {
            ObjectNode n = arr.addObject();
            n.put("createdAt", o.getCreatedAt().toString());
            n.put("direction", o.getDirection() != null ? o.getDirection().name() : null);
            n.put("confidence", o.getConfidence());
            n.put("horizon", o.getHorizon() != null ? o.getHorizon().name() : null);
            n.put("trigger", o.getTrigger() != null ? o.getTrigger().name() : null);
            String reasoning = o.getReasoning();
            n.put("reasoningExcerpt", reasoning != null && reasoning.length() > 250
                    ? reasoning.substring(0, 250) + "..." : reasoning);
        }
        return out.toString();
    }
}
