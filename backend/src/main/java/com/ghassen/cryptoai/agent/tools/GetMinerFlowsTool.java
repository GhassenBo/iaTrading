package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.domain.WhaleTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class GetMinerFlowsTool implements AgentTool {

    private final OnchainMetricService metricService;
    private final WhaleTransactionRepository whaleTxRepo;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_miner_flows"; }

    @Override
    public String description() {
        return "Returns miner outflow data for BTC. High miner-to-exchange flows signal potential selling pressure.";
    }

    @Override
    public JsonNode inputSchema() {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("hours").put("type", "integer").put("description", "Time window in hours");
        return root;
    }

    @Override
    public String execute(JsonNode input) {
        int hours = input.path("hours").asInt(24);
        Instant since = Instant.now().minusSeconds((long) hours * 3600);

        BigDecimal minerOutflow24h = metricService.getLatestMetric("BTC", "miner_outflow_24h")
                .orElse(BigDecimal.ZERO);

        long minerToExchangeCount = whaleTxRepo.findByObservedAtAfterOrderByObservedAtDesc(since)
                .stream()
                .filter(tx -> "miner_to_exchange".equals(tx.getCategory()))
                .count();

        ObjectNode out = mapper.createObjectNode();
        out.put("period_hours", hours);
        out.put("miner_outflow_24h_btc", minerOutflow24h);
        out.put("miner_to_exchange_tx_count", minerToExchangeCount);
        return out.toString();
    }
}
