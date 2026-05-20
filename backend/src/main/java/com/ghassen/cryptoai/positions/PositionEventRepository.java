package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.domain.PositionEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PositionEventRepository extends JpaRepository<PositionEvent, Long> {
    List<PositionEvent> findByPositionIdOrderByAtDesc(Long positionId);
}
