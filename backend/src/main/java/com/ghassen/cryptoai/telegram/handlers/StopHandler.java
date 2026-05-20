package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class StopHandler implements CommandHandler {

    private final PositionService positionService;

    @Override public String command() { return "stop"; }
    @Override public String help() { return "/stop ID PRICE - update stop loss"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 2) return "Usage: /stop ID PRICE";
        try {
            Long id = Long.parseLong(args[0]);
            BigDecimal price = new BigDecimal(args[1]);
            Position p = positionService.setStopLoss(id, price);
            return "Stop loss for #" + p.getId() + " set to " + price;
        } catch (Exception e) {
            return "Failed: " + e.getMessage();
        }
    }
}
