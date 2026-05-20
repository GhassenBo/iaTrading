package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.alerts.dto.AlertLogDto;
import com.ghassen.cryptoai.domain.AlertLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AlertController {

    private final AlertLogRepository alertLogRepository;

    @GetMapping("/alerts")
    public List<AlertLogDto> list(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String symbol,
            @RequestParam(defaultValue = "50") int limit) {
        AlertLevel lvl = (level != null && !level.isBlank()) ? AlertLevel.fromString(level) : null;
        String sym = symbol != null ? symbol.toUpperCase() : null;
        var page = PageRequest.of(0, limit);
        List<?> data;
        if (lvl != null && sym != null) {
            data = alertLogRepository.findByLevelAndSymbolOrderBySentAtDesc(lvl, sym, page);
        } else if (lvl != null) {
            data = alertLogRepository.findByLevelOrderBySentAtDesc(lvl, page);
        } else if (sym != null) {
            data = alertLogRepository.findBySymbolOrderBySentAtDesc(sym, page);
        } else {
            data = alertLogRepository.findAllByOrderBySentAtDesc(page);
        }
        return data.stream()
                .map(a -> AlertLogDto.from((com.ghassen.cryptoai.domain.AlertLog) a))
                .toList();
    }
}
