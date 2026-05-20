package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.domain.NotificationMute;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MuteService {

    private final MuteRepository muteRepository;

    @Transactional
    public Instant muteFor(Duration duration) {
        Instant until = Instant.now().plus(duration);
        muteRepository.save(NotificationMute.builder()
                .mutedUntil(until)
                .createdAt(Instant.now())
                .build());
        return until;
    }

    @Transactional
    public void unmute() {
        List<NotificationMute> active = muteRepository.findByMutedUntilAfter(Instant.now());
        for (NotificationMute m : active) {
            m.setMutedUntil(Instant.now());
        }
        muteRepository.saveAll(active);
    }

    public boolean isMuted() {
        return muteRepository.findTopByOrderByMutedUntilDesc()
                .map(m -> m.getMutedUntil().isAfter(Instant.now()))
                .orElse(false);
    }

    public Optional<Instant> mutedUntil() {
        return muteRepository.findTopByOrderByMutedUntilDesc()
                .map(NotificationMute::getMutedUntil)
                .filter(t -> t.isAfter(Instant.now()));
    }
}
