package com.ghassen.cryptoai.agent;

import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AgentScheduler {

    private final AgentOrchestrator agent;
    private final AppProperties props;

    @Scheduled(initialDelay = 120_000, fixedDelayString = "#{${app.agent-interval-minutes:15} * 60 * 1000}")
    public void scheduledCycle() {
        if (props.getAnthropic().getApiKey() == null || props.getAnthropic().getApiKey().isBlank()) {
            log.debug("Skipping scheduled agent cycle - no API key");
            return;
        }
        for (String symbol : props.getSymbols()) {
            try {
                agent.runCycle(symbol, OpinionTrigger.SCHEDULED, null);
            } catch (Exception e) {
                log.error("Scheduled cycle failed for {}: {}", symbol, e.getMessage());
            }
        }
    }
}
