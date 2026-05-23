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
        private Long allowedChatId;
    }

    @Data
    public static class Onchain {
        private String etherscanApiKey = "";
        private long walletMovementMinUsd = 5_000_000;
        private long netflowThresholdBtcUsd = 50_000_000;
        private long netflowThresholdEthUsd = 20_000_000;
        private long stablecoinToExchangeThresholdUsd = 100_000_000;
        private long walletPollIntervalMs = 300_000;
        private long stablecoinIntervalMs = 900_000;
        private long mempoolIntervalMs = 120_000;
    }

    private Onchain onchain = new Onchain();
}
