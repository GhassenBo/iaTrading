package com.ghassen.cryptoai.onchain.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OnchainMetricRepository extends JpaRepository<OnchainMetric, Object> {

    Optional<OnchainMetric> findTopBySymbolAndMetricOrderByTimeDesc(String symbol, String metric);

    List<OnchainMetric> findBySymbolAndMetricAndTimeAfterOrderByTimeAsc(String symbol, String metric, Instant since);
}
