package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CloseHandler implements CommandHandler {

    private final PositionService positionService;

    @Override public String command() { return "close"; }
    @Override public String help() { return "/close ID [PRICE] - close a position (current price by default)"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 1) return "Usage: /close ID [PRICE]";
        try {
            Long id = Long.parseLong(args[0]);
            BigDecimal price = args.length >= 2 ? new BigDecimal(args[1]) : null;
            Position closed = positionService.closePosition(id, price);
            return "Closed position #%d @ %s (entry %s)".formatted(
                    closed.getId(), closed.getExitPrice(), closed.getEntryPrice()
            );
        } catch (Exception e) {
            return "Failed: " + e.getMessage();
        }
    }
}
