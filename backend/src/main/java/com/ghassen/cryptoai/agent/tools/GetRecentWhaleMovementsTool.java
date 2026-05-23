package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.onchain.domain.TrackedWalletEvent;
import com.ghassen.cryptoai.onchain.domain.TrackedWalletEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetRecentWhaleMovementsTool implements AgentTool {

    private final TrackedWalletEventRepository eventRepo;
    private final ObjectMapper mapper;

    @Override
    public String name() { return "get_recent_whale_movements"; }

    @Override
    public String description() {
        return "Returns recent large movements from tracked whale wallets (exchanges, treasuries, miners, corporate).";
    }

    @Override
    public JsonNode inputSchema() {
        ObjectNode root = mapper.createObjectNode();
        root.put("type", "object");
        ObjectNode props = root.putObject("properties");
        props.putObject("hours").put("type", "integer").put("description", "How many hours back (1-24)");
        return root;
    }

    @Override
    public String execute(JsonNode input) {
        int hours = input.path("hours").asInt(24);
        Instant since = Instant.now().minusSeconds((long) hours * 3600);

        List<TrackedWalletEvent> events = eventRepo.findByObservedAtAfterOrderByObservedAtDesc(since);

        ArrayNode arr = mapper.createArrayNode();
        for (TrackedWalletEvent event : events) {
            if (event.getDeltaUsd() == null) continue;
            ObjectNode item = arr.addObject();
            if (event.getWallet() != null) {
                item.put("label", event.getWallet().getLabel());
                item.put("entity", event.getWallet().getEntity());
                item.put("category", event.getWallet().getCategory());
                item.put("chain", event.getWallet().getChain());
            }
            item.put("delta_usd", event.getDeltaUsd());
            item.put("delta_native", event.getDeltaNative());
            item.put("observed_at", event.getObservedAt().toString());
        }

        ObjectNode out = mapper.createObjectNode();
        out.put("hours", hours);
        out.put("count", events.size());
        out.set("movements", arr);
        return out.toString();
    }
}
