package com.ghassen.cryptoai.agent;

import com.ghassen.cryptoai.domain.Opinion;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OpinionRepository extends JpaRepository<Opinion, Long> {

    List<Opinion> findBySymbolOrderByCreatedAtDesc(String symbol, Pageable pageable);

    Optional<Opinion> findTopBySymbolOrderByCreatedAtDesc(String symbol);

    List<Opinion> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT o FROM Opinion o WHERE o.symbol = :symbol AND o.createdAt >= :since ORDER BY o.createdAt DESC")
    List<Opinion> findRecentBySymbol(@Param("symbol") String symbol, @Param("since") Instant since);
}
