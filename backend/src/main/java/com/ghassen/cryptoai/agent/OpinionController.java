package com.ghassen.cryptoai.agent;

import com.ghassen.cryptoai.agent.dto.OpinionDto;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OpinionController {

    private final OpinionRepository opinionRepository;
    private final AgentOrchestrator agent;

    @GetMapping("/opinions")
    public List<OpinionDto> list(
            @RequestParam(required = false) String symbol,
            @RequestParam(defaultValue = "20") int limit) {
        if (symbol != null && !symbol.isBlank()) {
            return opinionRepository.findBySymbolOrderByCreatedAtDesc(
                    symbol.toUpperCase(), PageRequest.of(0, limit))
                    .stream().map(OpinionDto::from).toList();
        }
        return opinionRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit))
                .stream().map(OpinionDto::from).toList();
    }

    @GetMapping("/opinions/{id}")
    public OpinionDto get(@PathVariable Long id) {
        return opinionRepository.findById(id).map(OpinionDto::from).orElse(null);
    }

    @PostMapping("/opinions/run")
    public OpinionDto runNow(@RequestParam String symbol) {
        return OpinionDto.from(agent.runCycle(symbol.toUpperCase(), OpinionTrigger.SCHEDULED,
                "Manual run triggered via API"));
    }
}
