package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.domain.*;
import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.positions.dto.OpenPositionRequest;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import com.ghassen.cryptoai.positions.dto.UpdatePositionRequest;
import com.ghassen.cryptoai.positions.events.PositionClosedEvent;
import com.ghassen.cryptoai.positions.events.PositionOpenedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PositionService {

    private final PositionRepository positionRepository;
    private final PositionEventRepository eventRepository;
    private final CandleService candleService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Position openPosition(OpenPositionRequest req) {
        Position p = Position.builder()
                .symbol(req.symbol().toUpperCase())
                .side(Side.fromString(req.side()))
                .entryPrice(req.entryPrice())
                .quantity(req.quantity())
                .entryAt(Instant.now())
                .status(PositionStatus.OPEN)
                .stopLoss(req.stopLoss())
                .takeProfit(req.takeProfit())
                .notes(req.notes())
                .createdVia(req.createdVia() != null ? req.createdVia() : CreatedVia.WEB)
                .build();

        Position saved = positionRepository.save(p);
        recordEvent(saved.getId(), PositionEventType.OPENED, null);
        eventPublisher.publishEvent(new PositionOpenedEvent(this, saved));
        log.info("Position opened: id={} {} {} {} @ {}", saved.getId(), saved.getSymbol(),
                saved.getSide(), saved.getQuantity(), saved.getEntryPrice());
        return saved;
    }

    @Transactional
    public Position closePosition(Long id, BigDecimal exitPrice) {
        Position p = positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found: " + id));
        if (p.getStatus() == PositionStatus.CLOSED) {
            throw new IllegalStateException("Position already closed");
        }
        BigDecimal price = exitPrice != null ? exitPrice : candleService.getLatestPrice(p.getSymbol());
        p.setExitPrice(price);
        p.setExitAt(Instant.now());
        p.setStatus(PositionStatus.CLOSED);
        Position saved = positionRepository.save(p);

        BigDecimal realizedPnl = computePnl(p.getEntryPrice(), price, p.getQuantity(), p.getSide());
        recordEvent(saved.getId(), PositionEventType.CLOSED,
                "{\"exitPrice\":" + price + ",\"realizedPnl\":" + realizedPnl + "}");
        eventPublisher.publishEvent(new PositionClosedEvent(this, saved, realizedPnl));
        log.info("Position closed: id={} pnl={}", saved.getId(), realizedPnl);
        return saved;
    }

    @Transactional
    public Position setStopLoss(Long id, BigDecimal price) {
        Position p = positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found: " + id));
        p.setStopLoss(price);
        Position saved = positionRepository.save(p);
        recordEvent(id, PositionEventType.STOP_SET, "{\"stop\":" + price + "}");
        return saved;
    }

    @Transactional
    public Position setTakeProfit(Long id, BigDecimal price) {
        Position p = positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found: " + id));
        p.setTakeProfit(price);
        Position saved = positionRepository.save(p);
        recordEvent(id, PositionEventType.TARGET_HIT, "{\"target\":" + price + "}");
        return saved;
    }

    @Transactional
    public Position update(Long id, UpdatePositionRequest req) {
        Position p = positionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Position not found: " + id));
        if (req.stopLoss() != null) p.setStopLoss(req.stopLoss());
        if (req.takeProfit() != null) p.setTakeProfit(req.takeProfit());
        if (req.notes() != null) p.setNotes(req.notes());
        return positionRepository.save(p);
    }

    public List<PositionDto> listOpen(String symbolFilter) {
        List<Position> positions;
        if (symbolFilter != null && !symbolFilter.isBlank()) {
            positions = positionRepository.findBySymbolAndStatusOrderByEntryAtDesc(
                    symbolFilter.toUpperCase(), PositionStatus.OPEN);
        } else {
            positions = positionRepository.findByStatusOrderByEntryAtDesc(PositionStatus.OPEN);
        }
        return enrich(positions);
    }

    public List<PositionDto> listClosed(int limit) {
        return positionRepository.findByStatusOrderByExitAtDesc(
                        PositionStatus.CLOSED, PageRequest.of(0, limit))
                .stream().map(p -> PositionDto.from(p, null)).toList();
    }

    public List<PositionDto> listAll(int limit) {
        return positionRepository.findAllByOrderByEntryAtDesc(PageRequest.of(0, limit))
                .stream().map(p -> PositionDto.from(p, candleService.getLatestPrice(p.getSymbol())))
                .toList();
    }

    public Optional<Position> findById(Long id) {
        return positionRepository.findById(id);
    }

    public PositionDto findDto(Long id) {
        return positionRepository.findById(id)
                .map(p -> PositionDto.from(p, candleService.getLatestPrice(p.getSymbol())))
                .orElse(null);
    }

    public PortfolioSnapshot getPortfolioSnapshot() {
        List<PositionDto> open = listOpen(null);
        BigDecimal total = open.stream()
                .map(PositionDto::unrealizedPnl)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> exposure = new HashMap<>();
        for (PositionDto d : open) {
            BigDecimal value = d.entryPrice().multiply(d.quantity());
            exposure.merge(d.symbol(), value, BigDecimal::add);
        }
        int closedCount = positionRepository.findByStatusOrderByExitAtDesc(
                PositionStatus.CLOSED, PageRequest.of(0, 1000)).size();
        return new PortfolioSnapshot(open, total, exposure, open.size(), closedCount);
    }

    public List<Position> getOpenPositionsForSymbol(String symbol) {
        return positionRepository.findBySymbolAndStatusOrderByEntryAtDesc(
                symbol.toUpperCase(), PositionStatus.OPEN);
    }

    private List<PositionDto> enrich(List<Position> positions) {
        return positions.stream().map(p -> {
            BigDecimal price = candleService.getLatestPrice(p.getSymbol());
            return PositionDto.from(p, price);
        }).toList();
    }

    private void recordEvent(Long positionId, PositionEventType type, String payload) {
        eventRepository.save(PositionEvent.builder()
                .positionId(positionId)
                .at(Instant.now())
                .eventType(type)
                .payload(payload)
                .build());
    }

    private BigDecimal computePnl(BigDecimal entry, BigDecimal exit, BigDecimal qty, Side side) {
        if (entry == null || exit == null || qty == null) return BigDecimal.ZERO;
        BigDecimal diff = side == Side.LONG ? exit.subtract(entry) : entry.subtract(exit);
        return diff.multiply(qty).setScale(8, RoundingMode.HALF_UP);
    }
}
