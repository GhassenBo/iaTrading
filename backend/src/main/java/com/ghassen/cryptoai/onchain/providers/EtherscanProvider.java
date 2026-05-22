package com.ghassen.cryptoai.onchain.providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.ghassen.cryptoai.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class EtherscanProvider implements OnchainProvider {

    private static final BigDecimal WEI_PER_ETH = BigDecimal.TEN.pow(18);

    private final WebClient genericWebClient;
    private final AppProperties appProperties;

    @Override
    public String name() { return "etherscan"; }

    @Override
    public String chain() { return "ETH"; }

    @Override
    public BigDecimal getBalance(String address) {
        try {
            String apiKey = appProperties.getOnchain().getEtherscanApiKey();
            JsonNode resp = genericWebClient.get()
                    .uri("https://api.etherscan.io/api?module=account&action=balance&address={addr}&tag=latest&apikey={key}",
                            address, apiKey)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (resp == null || !resp.has("result")) return null;
            String status = resp.path("status").asText("0");
            if (!"1".equals(status)) {
                log.warn("Etherscan error for {}: {}", address, resp.path("message").asText());
                return null;
            }
            BigDecimal weiBalance = new BigDecimal(resp.get("result").asText());
            return weiBalance.divide(WEI_PER_ETH, 8, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.warn("EtherscanProvider.getBalance failed for {}: {}", address, e.getMessage());
            return null;
        }
    }

    public BigDecimal getErc20Balance(String address, String contractAddress) {
        try {
            String apiKey = appProperties.getOnchain().getEtherscanApiKey();
            JsonNode resp = genericWebClient.get()
                    .uri("https://api.etherscan.io/api?module=account&action=tokenbalance&contractaddress={contract}&address={addr}&tag=latest&apikey={key}",
                            contractAddress, address, apiKey)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (resp == null || !resp.has("result")) return null;
            String status = resp.path("status").asText("0");
            if (!"1".equals(status)) {
                log.warn("Etherscan ERC20 error for {}: {}", address, resp.path("message").asText());
                return null;
            }
            BigDecimal rawBalance = new BigDecimal(resp.get("result").asText());
            return rawBalance.divide(BigDecimal.TEN.pow(6), 6, RoundingMode.HALF_UP);
        } catch (Exception e) {
            log.warn("EtherscanProvider.getErc20Balance failed for {}: {}", address, e.getMessage());
            return null;
        }
    }

    public void sleepForRateLimit() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
