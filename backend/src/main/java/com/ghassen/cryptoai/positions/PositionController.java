package com.ghassen.cryptoai.positions;

import com.ghassen.cryptoai.positions.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;

    @GetMapping("/positions")
    public List<PositionDto> listPositions(
            @RequestParam(defaultValue = "open") String status,
            @RequestParam(required = false) String symbol,
            @RequestParam(defaultValue = "100") int limit) {
        return switch (status.toLowerCase()) {
            case "open" -> positionService.listOpen(symbol);
            case "closed" -> positionService.listClosed(limit);
            default -> positionService.listAll(limit);
        };
    }

    @GetMapping("/positions/{id}")
    public ResponseEntity<PositionDto> getPosition(@PathVariable Long id) {
        PositionDto dto = positionService.findDto(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @PostMapping("/positions")
    public PositionDto open(@RequestBody OpenPositionRequest req) {
        return PositionDto.from(positionService.openPosition(req), req.entryPrice());
    }

    @PatchMapping("/positions/{id}")
    public PositionDto update(@PathVariable Long id, @RequestBody UpdatePositionRequest req) {
        return PositionDto.from(positionService.update(id, req), null);
    }

    @PostMapping("/positions/{id}/close")
    public PositionDto close(@PathVariable Long id, @RequestBody CloseRequest req) {
        return PositionDto.from(positionService.closePosition(id, req.exitPrice()), req.exitPrice());
    }

    @PostMapping("/positions/{id}/stop")
    public PositionDto setStop(@PathVariable Long id, @RequestBody PriceRequest req) {
        return PositionDto.from(positionService.setStopLoss(id, req.price()), null);
    }

    @PostMapping("/positions/{id}/target")
    public PositionDto setTarget(@PathVariable Long id, @RequestBody PriceRequest req) {
        return PositionDto.from(positionService.setTakeProfit(id, req.price()), null);
    }

    @GetMapping("/portfolio/snapshot")
    public PortfolioSnapshot snapshot() {
        return positionService.getPortfolioSnapshot();
    }
}
