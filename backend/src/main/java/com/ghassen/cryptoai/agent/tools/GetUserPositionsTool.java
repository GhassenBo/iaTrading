package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetUserPositionsTool implements AgentTool {

    private final PositionService positionService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_user_positions"; }

    @Override public String description() {
        return "Returns the user's currently OPEN positions for the given symbol, with entry, quantity, stop, target and live unrealized P&L. Call this first - if positions exist, your analysis must center on them.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.symbolOnly(); }

    @Override public String execute(JsonNode input) {
        String symbol = input.get("symbol").asText().toUpperCase();
        List<PositionDto> open = positionService.listOpen(symbol);
        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        out.put("count", open.size());
        ArrayNode arr = out.putArray("positions");
        for (PositionDto p : open) {
            ObjectNode n = arr.addObject();
            n.put("id", p.id());
            n.put("side", p.side());
            n.put("entryPrice", p.entryPrice());
            n.put("quantity", p.quantity());
            n.put("entryAt", p.entryAt().toString());
            n.put("stopLoss", p.stopLoss());
            n.put("takeProfit", p.takeProfit());
            n.put("currentPrice", p.currentPrice());
            n.put("unrealizedPnl", p.unrealizedPnl());
            n.put("unrealizedPnlPct", p.unrealizedPnlPct());
            n.put("notes", p.notes());
        }
        return out.toString();
    }
}
