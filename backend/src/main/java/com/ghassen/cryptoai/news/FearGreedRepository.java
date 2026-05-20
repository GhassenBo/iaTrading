package com.ghassen.cryptoai.news;

import com.ghassen.cryptoai.domain.FearGreedSnapshot;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FearGreedRepository extends JpaRepository<FearGreedSnapshot, Long> {
    Optional<FearGreedSnapshot> findTopByOrderByFetchedAtDesc();

    List<FearGreedSnapshot> findAllByOrderByFetchedAtDesc(Pageable pageable);
}
