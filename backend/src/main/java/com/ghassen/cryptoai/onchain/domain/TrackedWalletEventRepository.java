package com.ghassen.cryptoai.onchain.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TrackedWalletEventRepository extends JpaRepository<TrackedWalletEvent, Long> {

    List<TrackedWalletEvent> findByObservedAtAfterOrderByObservedAtDesc(Instant since);

    List<TrackedWalletEvent> findByWalletIdAndObservedAtAfterOrderByObservedAtDesc(Long walletId, Instant since);
}
