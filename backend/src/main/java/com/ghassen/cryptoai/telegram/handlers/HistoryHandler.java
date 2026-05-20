package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.PositionDto;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HistoryHandler implements CommandHandler {

    private final PositionService positionService;

    @Override public String command() { return "history"; }
    @Override public String help() { return "/history [LIMIT] - recent closed positions"; }

    @Override
    public String handle(long chatId, String[] args) {
        int limit = 10;
        if (args.length >= 1) {
            try { limit = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        List<PositionDto> closed = positionService.listClosed(limit);
        if (closed.isEmpty()) return "No closed positions";
        StringBuilder sb = new StringBuilder("Closed positions (last ").append(closed.size()).append("):\n\n");
        for (PositionDto p : closed) {
            sb.append("#").append(p.id()).append(" ").append(p.symbol())
                    .append(" ").append(p.side())
                    .append(" qty=").append(p.quantity())
                    .append(" entry=").append(p.entryPrice())
                    .append(" exit=").append(p.exitPrice());
            if (p.realizedPnl() != null) sb.append(" P&L=").append(p.realizedPnl());
            sb.append("\n");
        }
        return sb.toString();
    }
}
