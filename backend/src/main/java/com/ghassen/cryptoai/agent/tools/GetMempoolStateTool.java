package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class GetMempoolStateTool implements AgentTool {

    private final OnchainMetricService metricService;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_mempool_state"; }

    @Override
    public String description() {
        return "Returns the current Bitcoin mempool state: pending transaction count and total fee value.";
    }

    @Override
    public JsonNode inputSchema() {
        return ToolSchemas.noParams();
    }

    @Override
    public String execute(JsonNode input) {
        BigDecimal count = metricService.getLatestMetric("BTC", "mempool_pending_count")
                .orElse(BigDecimal.ZERO);
        BigDecimal valueBtc = metricService.getLatestMetric("BTC", "mempool_pending_value_btc")
                .orElse(BigDecimal.ZERO);

        ObjectNode out = mapper.createObjectNode();
        out.put("pending_count", count.intValue());
        out.put("pending_total_btc", valueBtc);
        out.put("congested", count.intValue() > 150_000);
        return out.toString();
    }
}
