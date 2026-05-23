package com.ghassen.cryptoai.detector;

import com.ghassen.cryptoai.agent.AgentOrchestrator;
import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import com.ghassen.cryptoai.indicators.IndicatorService;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.news.FundingRateService;
import com.ghassen.cryptoai.news.NewsAggregatorService;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.positions.PositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OpportunityDetectorScheduler {

    private final List<OpportunityRule> rules;
    private final EscalationDecider escalationDecider;
    private final AgentOrchestrator agent;
    private final IndicatorService indicatorService;
    private final CandleService candleService;
    private final PositionService positionService;
    private final NewsAggregatorService newsService;
    private final FundingRateService fundingRateService;
    private final AppProperties props;
    private final OnchainMetricService onchainMetricService;

    @Scheduled(initialDelay = 60_000, fixedDelayString = "#{${app.detector-interval-seconds:90} * 1000}")
    public void evaluateAll() {
        String correlationId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("correlationId", correlationId);
        try {
            for (String symbol : props.getSymbols()) {
                try {
                    evaluate(symbol);
                } catch (Exception e) {
                    log.error("Detector failed for {}: {}", symbol, e.getMessage());
                }
            }
        } finally {
            MDC.clear();
        }
    }

    public void evaluate(String symbol) {
        MarketContext ctx = buildContext(symbol);
        if (ctx.getIndicators().isEmpty()) {
            log.debug("Detector: skipping {} - no indicators yet", symbol);
            return;
        }

        List<OpportunitySignal> signals = new ArrayList<>();
        for (OpportunityRule rule : rules) {
            try {
                rule.evaluate(ctx).ifPresent(signals::add);
            } catch (Exception e) {
                log.warn("Rule {} failed: {}", rule.name(), e.getMessage());
            }
        }
        if (signals.isEmpty()) {
            log.debug("Detector: no signals for {}", symbol);
            return;
        }

        log.info("Detector: {} signals for {} -> {}",
                signals.size(), symbol,
                signals.stream().map(s -> s.ruleName() + "(" + s.strength() + ")").collect(Collectors.joining(", ")));

        if (escalationDecider.shouldEscalate(symbol, signals)) {
            String context = formatSignalsAsContext(signals);
            log.info("Escalating to agent: {}", symbol);
            try {
                if (props.getAnthropic().getApiKey() != null && !props.getAnthropic().getApiKey().isBlank()) {
                    agent.runCycle(symbol, OpinionTrigger.OPPORTUNITY_DETECTOR, context);
                } else {
                    log.warn("Cannot escalate - no Anthropic key configured");
                }
            } catch (Exception e) {
                log.error("Agent escalation failed for {}: {}", symbol, e.getMessage());
            }
        }
    }

    private MarketContext buildContext(String symbol) {
        Map<String, IndicatorSnapshot> indicators = indicatorService.computeAllTimeframes(
                symbol, props.getTimeframes());
        BigDecimal price = candleService.getLatestPrice(symbol);
        Optional<BigDecimal> funding = fundingRateService.getFundingRate(symbol);

        return MarketContext.builder()
                .symbol(symbol)
                .currentPrice(price)
                .indicators(indicators)
                .openPositions(positionService.getOpenPositionsForSymbol(symbol))
                .recentNews(newsService.getRecent(Instant.now().minus(Duration.ofHours(2))))
                .fundingRate(funding.orElse(null))
                .onchainContext(onchainMetricService.buildOnchainContext(symbol))
                .build();
    }

    private String formatSignalsAsContext(List<OpportunitySignal> signals) {
        StringBuilder sb = new StringBuilder("Le détecteur d'opportunités a déclenché ");
        sb.append(signals.size()).append(" signal(s):\n");
        for (OpportunitySignal s : signals) {
            sb.append("- [").append(s.strength()).append("] ")
                    .append(s.ruleName()).append(": ")
                    .append(s.description()).append("\n");
            if (s.details() != null && !s.details().isEmpty()) {
                sb.append("  details: ").append(s.details()).append("\n");
            }
        }
        sb.append("\nQualifie cette situation et indique ce qu'il faut faire.");
        return sb.toString();
    }
}
