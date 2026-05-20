package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.domain.PositionStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PositionRepository extends JpaRepository<Position, Long> {

    List<Position> findByStatusOrderByEntryAtDesc(PositionStatus status);

    List<Position> findBySymbolAndStatusOrderByEntryAtDesc(String symbol, PositionStatus status);

    List<Position> findByStatusOrderByExitAtDesc(PositionStatus status, Pageable pageable);

    List<Position> findAllByOrderByEntryAtDesc(Pageable pageable);
}
