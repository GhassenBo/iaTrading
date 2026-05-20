package com.ghassen.cryptoai.detector.rules;

import com.ghassen.cryptoai.detector.MarketContext;
import com.ghassen.cryptoai.detector.OpportunityRule;
import com.ghassen.cryptoai.detector.OpportunitySignal;
import com.ghassen.cryptoai.detector.SignalStrength;
import com.ghassen.cryptoai.domain.NewsItem;
import com.ghassen.cryptoai.domain.NewsSentiment;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class NewsImpactRule implements OpportunityRule {

    private static final List<String> HOT_KEYWORDS = List.of(
            "etf", "sec", "halving", "fed", "fomc", "approval", "rejection",
            "ban", "regulation", "hack", "exploit", "lawsuit"
    );

    @Override public String name() { return "NewsImpact"; }

    @Override
    public Optional<OpportunitySignal> evaluate(MarketContext ctx) {
        if (ctx.getRecentNews() == null || ctx.getRecentNews().isEmpty()) return Optional.empty();
        Instant cutoff = Instant.now().minus(Duration.ofHours(1));
        for (NewsItem n : ctx.getRecentNews()) {
            if (n.getPublishedAt() == null || n.getPublishedAt().isBefore(cutoff)) continue;
            if (n.getSentiment() == null || n.getSentiment() == NewsSentiment.NEUTRAL) continue;
            String text = (n.getTitle() + " " + (n.getSummary() == null ? "" : n.getSummary())).toLowerCase();
            boolean hasKeyword = HOT_KEYWORDS.stream().anyMatch(text::contains);
            if (!hasKeyword) continue;

            Map<String, Object> details = new HashMap<>();
            details.put("source", n.getSource());
            details.put("title", n.getTitle());
            details.put("sentiment", n.getSentiment().name());
            details.put("publishedAt", n.getPublishedAt().toString());
            return Optional.of(new OpportunitySignal(
                    name(), SignalStrength.HIGH,
                    "Impactful news (%s): %s".formatted(n.getSentiment().name(), n.getTitle()),
                    details
            ));
        }
        return Optional.empty();
    }
}
