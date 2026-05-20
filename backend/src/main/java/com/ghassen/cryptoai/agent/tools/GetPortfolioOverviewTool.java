package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.positions.PortfolioSnapshot;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GetPortfolioOverviewTool implements AgentTool {

    private final PositionService positionService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_portfolio_overview"; }

    @Override public String description() {
        return "Returns a high-level overview of the user's entire portfolio: all open positions across symbols, total unrealized P&L, and exposure per symbol.";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.noParams(); }

    @Override public String execute(JsonNode input) {
        PortfolioSnapshot snap = positionService.getPortfolioSnapshot();
        ObjectNode out = mapper.createObjectNode();
        out.put("openCount", snap.openCount());
        out.put("closedCount", snap.closedCount());
        out.put("totalUnrealizedPnl", snap.totalUnrealizedPnl());
        ObjectNode exp = out.putObject("exposureBySymbol");
        for (Map.Entry<String, BigDecimal> e : snap.exposureBySymbol().entrySet()) {
            exp.put(e.getKey(), e.getValue());
        }
        ArrayNode arr = out.putArray("positions");
        for (PositionDto p : snap.openPositions()) {
            ObjectNode n = arr.addObject();
            n.put("id", p.id());
            n.put("symbol", p.symbol());
            n.put("side", p.side());
            n.put("entryPrice", p.entryPrice());
            n.put("quantity", p.quantity());
            n.put("currentPrice", p.currentPrice());
            n.put("unrealizedPnlPct", p.unrealizedPnlPct());
        }
        return out.toString();
    }
}
