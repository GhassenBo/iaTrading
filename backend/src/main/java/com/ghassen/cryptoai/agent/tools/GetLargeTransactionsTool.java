package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import com.ghassen.cryptoai.onchain.domain.WhaleTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLargeTransactionsTool implements AgentTool {

    private final WhaleTransactionRepository whaleTxRepo;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_large_transactions"; }

    @Override
    public String description() {
        return "Returns large on-chain transactions (whale movements) for a symbol above a USD threshold.";
    }

    @Override
    public JsonNode inputSchema() {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("symbol").put("type", "string").put("description", "Symbol like BTCUSDT");
        props.putObject("min_usd").put("type", "number").put("description", "Minimum USD value");
        props.putObject("hours").put("type", "integer").put("description", "How many hours back");
        root.putArray("required").add("symbol");
        return root;
    }

    @Override
    public String execute(JsonNode input) {
        String symbol = input.path("symbol").asText("BTCUSDT");
        double minUsd = input.path("min_usd").asDouble(5_000_000);
        int hours = input.path("hours").asInt(24);
        Instant since = Instant.now().minusSeconds((long) hours * 3600);

        List<WhaleTransaction> txs = whaleTxRepo
                .findBySymbolAndObservedAtAfterOrderByObservedAtDesc(symbol, since)
                .stream()
                .filter(tx -> tx.getAmountUsd().compareTo(BigDecimal.valueOf(minUsd)) >= 0)
                .toList();

        ArrayNode arr = mapper.createArrayNode();
        for (WhaleTransaction tx : txs) {
            ObjectNode item = arr.addObject();
            item.put("amount_usd", tx.getAmountUsd());
            item.put("amount_native", tx.getAmountNative());
            item.put("from_label", tx.getFromLabel());
            item.put("to_label", tx.getToLabel());
            item.put("category", tx.getCategory());
            item.put("observed_at", tx.getObservedAt().toString());
        }

        ObjectNode out = mapper.createObjectNode();
        out.put("symbol", symbol);
        out.put("hours", hours);
        out.put("count", txs.size());
        out.set("transactions", arr);
        return out.toString();
    }
}
