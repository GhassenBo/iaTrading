package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.domain.AlertLevel;
import com.ghassen.cryptoai.domain.AlertLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CooldownManager {

    private final AlertLogRepository alertLogRepository;

    public boolean isInCooldown(String symbol, AlertLevel level) {
        Duration cooldown = cooldownFor(level);
        Optional<AlertLog> last = alertLogRepository
                .findTopBySymbolAndLevelOrderBySentAtDesc(symbol, level);
        return last.isPresent() && last.get().getSentAt().isAfter(Instant.now().minus(cooldown));
    }

    public Duration cooldownFor(AlertLevel level) {
        return switch (level) {
            case ACTION -> Duration.ofMinutes(15);
            case SIGNAL -> Duration.ofMinutes(60);
            case INFO -> Duration.ZERO;
        };
    }
}
