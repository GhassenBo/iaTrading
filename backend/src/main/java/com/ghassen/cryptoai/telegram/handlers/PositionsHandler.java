package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import com.ghassen.cryptoai.telegram.CommandHandler;
import com.ghassen.cryptoai.telegram.MessageFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PositionsHandler implements CommandHandler {

    private final PositionService positionService;
    private final MessageFormatter formatter;

    @Override public String command() { return "positions"; }
    @Override public String help() { return "/positions - all open positions with live P&L"; }

    @Override
    public String handle(long chatId, String[] args) {
        List<PositionDto> open = positionService.listOpen(null);
        if (open.isEmpty()) return "No open positions";
        StringBuilder sb = new StringBuilder("Open positions (").append(open.size()).append("):\n\n");
        for (PositionDto p : open) {
            sb.append(formatter.formatPosition(p)).append("\n\n");
        }
        return sb.toString().trim();
    }
}
