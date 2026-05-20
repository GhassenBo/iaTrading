package com.ghassen.cryptoai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Anthropic anthropic = new Anthropic();
    private Telegram telegram = new Telegram();
    private List<String> symbols = List.of("BTCUSDT", "ETHUSDT");
    private int agentIntervalMinutes = 15;
    private int detectorIntervalSeconds = 90;
    private List<String> timeframes = List.of("15m", "1h", "4h", "1d");

    @Data
    public static class Anthropic {
        private String apiKey;
        private String modelAgent = "claude-sonnet-4-6";
        private String modelLight = "claude-haiku-4-5-20251001";
    }

    @Data
    public static class Telegram {
        private String botToken;
        private String botUsername;
        private long allowedChatId;
    }
}
