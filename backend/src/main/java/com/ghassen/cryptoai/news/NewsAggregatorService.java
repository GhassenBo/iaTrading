package com.ghassen.cryptoai.news;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.domain.NewsItem;
import com.ghassen.cryptoai.domain.NewsSentiment;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewsAggregatorService {

    private final NewsItemRepository newsRepository;
    private final ObjectMapper objectMapper;

    private static final Map<String, String> FEEDS = Map.of(
            "CoinDesk", "https://www.coindesk.com/arc/outboundfeeds/rss/",
            "Cointelegraph", "https://cointelegraph.com/rss",
            "The Block", "https://www.theblock.co/rss.xml",
            "Decrypt", "https://decrypt.co/feed"
    );

    @Scheduled(initialDelayString = "60000", fixedDelayString = "900000")
    public void fetchAll() {
        log.info("Fetching news from {} sources", FEEDS.size());
        for (Map.Entry<String, String> e : FEEDS.entrySet()) {
            try {
                fetchFeed(e.getKey(), e.getValue());
            } catch (Exception ex) {
                log.warn("Feed fetch failed for {}: {}", e.getKey(), ex.getMessage());
            }
        }
    }

    @Transactional
    public void fetchFeed(String source, String url) throws Exception {
        SyndFeedInput input = new SyndFeedInput();
        SyndFeed feed = input.build(new XmlReader(new URL(url)));
        int saved = 0;
        for (SyndEntry entry : feed.getEntries()) {
            if (entry.getLink() == null || newsRepository.existsByUrl(entry.getLink())) continue;
            Instant publishedAt = entry.getPublishedDate() != null
                    ? entry.getPublishedDate().toInstant()
                    : Instant.now();
            String summary = entry.getDescription() != null
                    ? entry.getDescription().getValue() : null;
            if (summary != null && summary.length() > 1000) {
                summary = summary.substring(0, 1000);
            }
            NewsItem item = NewsItem.builder()
                    .source(source)
                    .title(entry.getTitle() != null ? entry.getTitle() : "(no title)")
                    .url(entry.getLink())
                    .publishedAt(publishedAt)
                    .fetchedAt(Instant.now())
                    .summary(summary)
                    .sentiment(simpleSentiment(entry.getTitle() + " " + (summary == null ? "" : summary)))
                    .keywords(extractKeywords(entry.getTitle()))
                    .build();
            try {
                newsRepository.save(item);
                saved++;
            } catch (Exception ex) {
                log.debug("Skipping duplicate or invalid: {}", entry.getLink());
            }
        }
        if (saved > 0) log.info("Saved {} new items from {}", saved, source);
    }

    private NewsSentiment simpleSentiment(String text) {
        if (text == null) return NewsSentiment.NEUTRAL;
        String lower = text.toLowerCase();
        int bull = countAny(lower, "rally", "surge", "soar", "bullish", "approval", "boom", "moon", "rebound", "all-time high", "etf inflow");
        int bear = countAny(lower, "crash", "plunge", "bearish", "ban", "rejection", "exploit", "hack", "collapse", "selloff", "etf outflow", "regulation");
        if (bull > bear) return NewsSentiment.BULLISH;
        if (bear > bull) return NewsSentiment.BEARISH;
        return NewsSentiment.NEUTRAL;
    }

    private int countAny(String text, String... words) {
        int count = 0;
        for (String w : words) if (text.contains(w)) count++;
        return count;
    }

    private String extractKeywords(String title) {
        if (title == null) return "[]";
        List<String> kws = List.of("ETF", "SEC", "Halving", "Fed", "FOMC", "Bitcoin", "Ethereum",
                "Solana", "regulation", "approval", "hack", "exploit").stream()
                .filter(k -> title.toLowerCase().contains(k.toLowerCase()))
                .toList();
        try {
            return objectMapper.writeValueAsString(kws);
        } catch (Exception e) {
            return "[]";
        }
    }

    public List<NewsItem> getRecent(Instant since) {
        return newsRepository.findByPublishedAtAfterOrderByPublishedAtDesc(since);
    }
}
