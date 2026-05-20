package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.domain.Candle;
import com.ghassen.cryptoai.domain.CandleId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CandleRepository extends JpaRepository<Candle, CandleId> {

    List<Candle> findBySymbolAndTimeframeOrderByTimeDesc(String symbol, String timeframe, Pageable pageable);

    Optional<Candle> findTopBySymbolAndTimeframeOrderByTimeDesc(String symbol, String timeframe);

    @Query("SELECT c FROM Candle c WHERE c.symbol = :symbol AND c.timeframe = :timeframe AND c.time >= :from ORDER BY c.time ASC")
    List<Candle> findBySymbolAndTimeframeAndTimeAfter(@Param("symbol") String symbol,
                                                     @Param("timeframe") String timeframe,
                                                     @Param("from") Instant from);
}
