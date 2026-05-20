package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.agent.OpinionEmittedEvent;
import com.ghassen.cryptoai.domain.*;
import com.ghassen.cryptoai.telegram.MessageFormatter;
import com.ghassen.cryptoai.telegram.TelegramSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AlertRouter {

    private final AlertLevelDecider levelDecider;
    private final CooldownManager cooldownManager;
    private final MuteService muteService;
    private final TelegramSender telegramSender;
    private final MessageFormatter formatter;
    private final AlertLogRepository alertLogRepository;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    @Transactional
    public void onOpinion(OpinionEmittedEvent event) {
        Opinion opinion = event.getOpinion();
        AlertLevel level = levelDecider.decide(opinion);
        log.info("AlertRouter: opinion={} level={} (suggested={})",
                opinion.getId(), level, opinion.getAlertLevel());

        if (level == AlertLevel.INFO) {
            log.debug("INFO-level opinion, logging only");
            return;
        }

        if (cooldownManager.isInCooldown(opinion.getSymbol(), level)) {
            log.info("Opinion {} suppressed by cooldown (symbol={} level={})",
                    opinion.getId(), opinion.getSymbol(), level);
            saveLog(opinion, level, formatter.titleFor(opinion, level),
                    formatter.bodyFor(opinion, level),
                    AlertChannel.DB_ONLY, AlertStatus.SUPPRESSED);
            return;
        }

        if (muteService.isMuted()) {
            log.info("Opinion {} silenced - mute active until {}",
                    opinion.getId(), muteService.mutedUntil().orElse(null));
            saveLog(opinion, level, formatter.titleFor(opinion, level),
                    formatter.bodyFor(opinion, level),
                    AlertChannel.DB_ONLY, AlertStatus.SUPPRESSED);
            return;
        }

        String title = formatter.titleFor(opinion, level);
        String body = formatter.bodyFor(opinion, level);
        boolean sent = telegramSender.sendMessage(body);

        AlertLog entry = saveLog(opinion, level, title, body,
                AlertChannel.TELEGRAM, sent ? AlertStatus.SENT : AlertStatus.FAILED);
        eventPublisher.publishEvent(new AlertSentEvent(this, entry));
    }

    private AlertLog saveLog(Opinion opinion, AlertLevel level, String title, String body,
                              AlertChannel channel, AlertStatus status) {
        AlertLog entry = AlertLog.builder()
                .opinionId(opinion.getId())
                .level(level)
                .symbol(opinion.getSymbol())
                .title(title)
                .body(body)
                .sentAt(Instant.now())
                .channel(channel)
                .status(status)
                .build();
        return alertLogRepository.save(entry);
    }
}
