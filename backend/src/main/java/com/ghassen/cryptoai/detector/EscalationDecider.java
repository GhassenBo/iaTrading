package com.ghassen.cryptoai.detector;

import com.ghassen.cryptoai.agent.OpinionRepository;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EscalationDecider {

    private static final int SCORE_THRESHOLD = 3;
    private static final Duration COOLDOWN = Duration.ofMinutes(5);

    private static final List<String> POSITION_RULES = List.of(
            "PriceApproachesPositionLevel", "PriceApproachesEntryLevel"
    );

    private final OpinionRepository opinionRepository;

    public boolean shouldEscalate(String symbol, List<OpportunitySignal> signals) {
        if (signals == null || signals.isEmpty()) return false;
        int score = signals.stream().mapToInt(s -> s.strength().getWeight()).sum();
        boolean hasHighPositionRule = signals.stream()
                .anyMatch(s -> POSITION_RULES.contains(s.ruleName())
                        && s.strength() == SignalStrength.HIGH);

        if (score < SCORE_THRESHOLD && !hasHighPositionRule) return false;

        Optional<Opinion> recent = opinionRepository.findTopBySymbolOrderByCreatedAtDesc(symbol);
        if (recent.isPresent()) {
            Opinion o = recent.get();
            if (o.getTrigger() == OpinionTrigger.OPPORTUNITY_DETECTOR
                    && o.getCreatedAt().isAfter(Instant.now().minus(COOLDOWN))) {
                return false;
            }
        }
        return true;
    }
}
