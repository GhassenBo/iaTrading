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
public class GetStablecoinFlowTool implements AgentTool {

    private final OnchainMetricService metricService;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_stablecoin_flow"; }

    @Override
    public String description() {
        return "Returns USDT and USDC supply changes. Positive supply growth indicates new capital entering crypto (bullish signal).";
    }

    @Override
    public JsonNode inputSchema() {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("hours").put("type", "integer").put("description", "Time window 1-72");
        return root;
    }

    @Override
    public String execute(JsonNode input) {
        int hours = input.path("hours").asInt(24);

        BigDecimal usdtChange = metricService.getLatestMetric("USDT", "stablecoin_supply_change_24h")
                .orElse(BigDecimal.ZERO);
        BigDecimal usdcChange = metricService.getLatestMetric("USDC", "stablecoin_supply_change_24h")
                .orElse(BigDecimal.ZERO);
        BigDecimal usdtSupply = metricService.getLatestMetric("USDT", "stablecoin_supply")
                .orElse(BigDecimal.ZERO);
        BigDecimal usdcSupply = metricService.getLatestMetric("USDC", "stablecoin_supply")
                .orElse(BigDecimal.ZERO);

        ObjectNode out = mapper.createObjectNode();
        out.put("hours", hours);
        out.put("usdt_supply", usdtSupply);
        out.put("usdc_supply", usdcSupply);
        out.put("usdt_supply_change_usd", usdtChange);
        out.put("usdc_supply_change_usd", usdcChange);
        out.put("total_change_usd", usdtChange.add(usdcChange));
        return out.toString();
    }
}
