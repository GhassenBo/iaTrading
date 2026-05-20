package com.ghassen.cryptoai.agent.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.ghassen.cryptoai.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

import java.time.Duration;

/**
 * Thin wrapper around the Anthropic Messages API (POST /v1/messages).
 * Sends a raw JSON request and returns the raw JSON response.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AnthropicMessagesClient {

    private final AppProperties props;
    private final WebClient anthropicWebClient;

    public JsonNode createMessage(JsonNode requestBody) {
        return createMessage(requestBody, Duration.ofMinutes(2));
    }

    public JsonNode createMessage(JsonNode requestBody, Duration timeout) {
        String apiKey = props.getAnthropic().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("ANTHROPIC_API_KEY is not configured");
        }
        return anthropicWebClient.post()
                .uri("/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .timeout(timeout)
                .retryWhen(Retry.backoff(2, Duration.ofSeconds(2))
                        .filter(e -> {
                            String msg = e.getMessage() != null ? e.getMessage() : "";
                            return msg.contains("429") || msg.contains("500")
                                    || msg.contains("502") || msg.contains("503");
                        })
                        .doBeforeRetry(rs -> log.warn("Retrying LLM call: {}", rs.failure().getMessage())))
                .block();
    }
}
