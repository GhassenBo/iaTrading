package com.ghassen.cryptoai.onchain.providers;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class MempoolSpaceProvider {

    private final WebClient genericWebClient;

    public JsonNode getMempoolStats() {
        try {
            return genericWebClient.get()
                    .uri("https://mempool.space/api/mempool")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
        } catch (Exception e) {
            log.warn("MempoolSpaceProvider.getMempoolStats failed: {}", e.getMessage());
            return null;
        }
    }

    public JsonNode getRecentLargeTxs() {
        try {
            return genericWebClient.get()
                    .uri("https://mempool.space/api/mempool/recent")
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
        } catch (Exception e) {
            log.warn("MempoolSpaceProvider.getRecentLargeTxs failed: {}", e.getMessage());
            return null;
        }
    }
}
