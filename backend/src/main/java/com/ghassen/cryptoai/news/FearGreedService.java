package com.ghassen.cryptoai.news;

import com.fasterxml.jackson.databind.JsonNode;
import com.ghassen.cryptoai.domain.FearGreedSnapshot;
import com.ghassen.cryptoai.news.dto.FearGreedDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FearGreedService {

    private final FearGreedRepository repository;
    private final WebClient genericWebClient;

    @Scheduled(initialDelayString = "30000", fixedDelayString = "3600000")
    public void fetch() {
        try {
            JsonNode response = genericWebClient.get()
                    .uri("https://api.alternative.me/fng/?limit=1")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            if (response == null || !response.has("data") || response.get("data").size() == 0) return;
            JsonNode item = response.get("data").get(0);
            int value = item.get("value").asInt();
            String label = item.get("value_classification").asText();

            FearGreedSnapshot snap = FearGreedSnapshot.builder()
                    .fetchedAt(Instant.now())
                    .value(value)
                    .label(label)
                    .build();
            repository.save(snap);
            log.info("Fear&Greed: {} ({})", value, label);
        } catch (Exception e) {
            log.warn("Failed to fetch Fear & Greed: {}", e.getMessage());
        }
    }

    public Optional<FearGreedSnapshot> getCurrent() {
        return repository.findTopByOrderByFetchedAtDesc();
    }

    public FearGreedDto getCurrentWithHistory(int limit) {
        List<FearGreedSnapshot> snaps = repository.findAllByOrderByFetchedAtDesc(PageRequest.of(0, limit));
        if (snaps.isEmpty()) return new FearGreedDto(null, null, null, List.of());
        FearGreedSnapshot current = snaps.get(0);
        List<FearGreedDto.HistoryPoint> history = snaps.stream()
                .map(s -> new FearGreedDto.HistoryPoint(s.getFetchedAt(), s.getValue(), s.getLabel()))
                .toList();
        return new FearGreedDto(current.getValue(), current.getLabel(), current.getFetchedAt(), history);
    }
}
