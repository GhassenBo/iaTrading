package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.domain.CreatedVia;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SellHandler implements CommandHandler {

    private final PositionService positionService;

    @Override public String command() { return "sell"; }
    @Override public String help() {
        return "/sell SYMBOL PRICE QTY [stop=X] [tp=Y] - open short position";
    }

    @Override
    public String handle(long chatId, String[] args) {
        return OrderArgs.parseAndOpen(args, "short", positionService, CreatedVia.TELEGRAM);
    }
}
