package com.ghassen.cryptoai.marketdata;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.domain.Candle;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.client.ReactorNettyWebSocketClient;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class BinanceWebSocketClient {

    private final AppProperties props;
    private final CandleService candleService;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    private final AtomicReference<Disposable> connection = new AtomicReference<>();

    @PostConstruct
    public void start() {
        connect();
    }

    @PreDestroy
    public void stop() {
        Disposable d = connection.get();
        if (d != null && !d.isDisposed()) d.dispose();
    }

    public void connect() {
        List<String> symbols = props.getSymbols();
        List<String> timeframes = props.getTimeframes();
        StringBuilder streams = new StringBuilder();
        for (String s : symbols) {
            for (String tf : timeframes) {
                if (streams.length() > 0) streams.append("/");
                streams.append(s.toLowerCase()).append("@kline_").append(tf);
            }
        }
        if (streams.length() == 0) {
            log.warn("No symbols/timeframes configured for WebSocket");
            return;
        }
        String url = "wss://stream.binance.com:9443/stream?streams=" + streams;
        log.info("Connecting to Binance WebSocket: {} streams", symbols.size() * timeframes.size());

        ReactorNettyWebSocketClient client = new ReactorNettyWebSocketClient();
        Disposable d = client.execute(URI.create(url), session ->
                session.receive()
                        .map(msg -> msg.getPayloadAsText())
                        .doOnNext(this::handleMessage)
                        .doOnError(e -> log.error("WS receive error: {}", e.getMessage()))
                        .then()
        )
        .doOnError(e -> log.error("WebSocket error: {}", e.getMessage()))
        .retryWhen(Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(2))
                .maxBackoff(Duration.ofMinutes(2))
                .doBeforeRetry(rs -> log.warn("Reconnecting Binance WS (attempt {})", rs.totalRetries() + 1)))
        .subscribe();

        connection.set(d);
    }

    private void handleMessage(String text) {
        try {
            JsonNode root = objectMapper.readTree(text);
            JsonNode data = root.has("data") ? root.get("data") : root;
            if (data == null || !data.has("k")) return;
            JsonNode k = data.get("k");
            boolean closed = k.get("x").asBoolean();
            if (!closed) return;

            String symbol = k.get("s").asText().toUpperCase();
            String timeframe = k.get("i").asText();
            long openTime = k.get("t").asLong();

            Candle candle = Candle.builder()
                    .symbol(symbol)
                    .timeframe(timeframe)
                    .time(Instant.ofEpochMilli(openTime))
                    .open(new BigDecimal(k.get("o").asText()))
                    .high(new BigDecimal(k.get("h").asText()))
                    .low(new BigDecimal(k.get("l").asText()))
                    .close(new BigDecimal(k.get("c").asText()))
                    .volume(new BigDecimal(k.get("v").asText()))
                    .build();

            candleService.persist(candle);
            eventPublisher.publishEvent(new CandleClosedEvent(this, candle));
            log.debug("Candle closed: {} {} @ {} close={}", symbol, timeframe, candle.getTime(), candle.getClose());
        } catch (Exception e) {
            log.warn("Failed to parse WS message: {}", e.getMessage());
        }
    }
}
