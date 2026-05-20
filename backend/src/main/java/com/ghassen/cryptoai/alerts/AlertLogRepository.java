package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.domain.AlertLevel;
import com.ghassen.cryptoai.domain.AlertLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AlertLogRepository extends JpaRepository<AlertLog, Long> {

    List<AlertLog> findAllByOrderBySentAtDesc(Pageable pageable);

    List<AlertLog> findBySymbolOrderBySentAtDesc(String symbol, Pageable pageable);

    List<AlertLog> findByLevelOrderBySentAtDesc(AlertLevel level, Pageable pageable);

    List<AlertLog> findByLevelAndSymbolOrderBySentAtDesc(AlertLevel level, String symbol, Pageable pageable);

    Optional<AlertLog> findTopBySymbolAndLevelOrderBySentAtDesc(String symbol, AlertLevel level);

    long countBySentAtAfter(Instant after);
}
