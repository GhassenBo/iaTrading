package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.domain.NotificationMute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MuteRepository extends JpaRepository<NotificationMute, Long> {
    Optional<NotificationMute> findTopByOrderByMutedUntilDesc();
    List<NotificationMute> findByMutedUntilAfter(Instant when);
}
