package com.ghassen.cryptoai.onchain.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface WhaleTransactionRepository extends JpaRepository<WhaleTransaction, Long> {

    List<WhaleTransaction> findBySymbolAndObservedAtAfterOrderByObservedAtDesc(String symbol, Instant since);

    List<WhaleTransaction> findByObservedAtAfterOrderByObservedAtDesc(Instant since);

    boolean existsByTxHash(String txHash);
}
