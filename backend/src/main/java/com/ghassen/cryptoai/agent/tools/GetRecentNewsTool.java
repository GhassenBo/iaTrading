package com.ghassen.cryptoai.agent.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ghassen.cryptoai.domain.NewsItem;
import com.ghassen.cryptoai.news.NewsAggregatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetRecentNewsTool implements AgentTool {

    private final NewsAggregatorService newsService;
    private final ObjectMapper mapper;

    @Override public String name() { return "get_recent_news"; }

    @Override public String description() {
        return "Returns recent news items with sentiment from the last N hours (default 6).";
    }

    @Override public JsonNode inputSchema() { return ToolSchemas.recentNews(); }

    @Override public String execute(JsonNode input) {
        int hours = input.has("hours") ? input.get("hours").asInt() : 6;
        Instant since = Instant.now().minus(Duration.ofHours(hours));
        List<NewsItem> items = newsService.getRecent(since);

        ObjectNode out = mapper.createObjectNode();
        out.put("hours", hours);
        out.put("count", items.size());
        ArrayNode arr = out.putArray("items");
        for (NewsItem n : items.stream().limit(15).toList()) {
            ObjectNode o = arr.addObject();
            o.put("source", n.getSource());
            o.put("title", n.getTitle());
            o.put("publishedAt", n.getPublishedAt().toString());
            o.put("sentiment", n.getSentiment() != null ? n.getSentiment().name() : "NEUTRAL");
            if (n.getSummary() != null) {
                String s = n.getSummary();
                o.put("summary", s.length() > 300 ? s.substring(0, 300) : s);
            }
        }
        return out.toString();
    }
}
