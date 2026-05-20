package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.agent.OpinionRepository;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import com.ghassen.cryptoai.telegram.CommandHandler;
import com.ghassen.cryptoai.telegram.MessageFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PositionHandler implements CommandHandler {

    private final PositionService positionService;
    private final OpinionRepository opinionRepository;
    private final MessageFormatter formatter;

    @Override public String command() { return "position"; }
    @Override public String help() { return "/position ID - detail of a position plus latest AI opinion"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 1) return "Usage: /position ID";
        try {
            Long id = Long.parseLong(args[0]);
            PositionDto dto = positionService.findDto(id);
            if (dto == null) return "Position not found: " + id;
            StringBuilder sb = new StringBuilder(formatter.formatPosition(dto));
            List<Opinion> recent = opinionRepository.findBySymbolOrderByCreatedAtDesc(
                    dto.symbol(), PageRequest.of(0, 1));
            if (!recent.isEmpty()) {
                Opinion o = recent.get(0);
                sb.append("\n\nLast AI opinion (").append(o.getDirection())
                        .append(", conf ").append(o.getConfidence()).append("):\n")
                        .append(truncate(o.getReasoning(), 400));
            }
            return sb.toString();
        } catch (NumberFormatException e) {
            return "Invalid id";
        }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}
