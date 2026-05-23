package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetExchangeFlowsTool implements AgentTool {

    private final OnchainMetricService metricService;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_exchange_flows"; }

    @Override
    public String description() {
        return "Returns exchange netflow data for a given symbol and time window. Positive = inflow to exchanges (bearish), negative = outflow (bullish).";
    }

    @Override
    public JsonNode inputSchema() {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string").put("description", "Symbol like BTCUSDT or ETHUSDT");
        props.putObject("hours").put("type", "integer").put("description", "Time window 1-24");
        root.putArray("required").add("symbol");
        return root;
    }

    @Override
    public String execute(JsonNode input) {
        String symbol = input.path("symbol").asText("BTCUSDT");
        int hours = input.path("hours").asInt(24);
        String chain = symbol.startsWith("BTC") ? "BTC" : "ETH";

        BigDecimal netflow1h = metricService.getLatestMetric(chain, "exchange_netflow_1h").orElse(BigDecimal.ZERO);
        BigDecimal netflow24h = metricService.getLatestMetric(chain, "exchange_netflow_24h").orElse(BigDecimal.ZERO);

        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        out.put("chain", chain);
        out.put("hours", hours);
        out.put("netflow_1h_native", netflow1h);
        out.put("netflow_24h_native", netflow24h);

        ArrayNode byExchange = out.putArray("by_exchange");
        for (String entity : List.of("binance", "coinbase", "kraken", "okx", "bybit", "bitfinex")) {
            BigDecimal nf = metricService.getLatestMetric(chain, "exchange_netflow_1h_" + entity)
                    .orElse(BigDecimal.ZERO);
            ObjectNode item = byExchange.addObject();
            item.put("name", entity);
            item.put("netflow_native", nf);
        }

        return out.toString();
    }
}
