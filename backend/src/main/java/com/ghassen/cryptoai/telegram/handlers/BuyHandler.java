package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.domain.CreatedVia;
import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.OpenPositionRequest;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class BuyHandler implements CommandHandler {

    private final PositionService positionService;

    @Override public String command() { return "buy"; }
    @Override public String help() {
        return "/buy SYMBOL PRICE QTY [stop=X] [tp=Y] - open long position";
    }

    @Override
    public String handle(long chatId, String[] args) {
        return OrderArgs.parseAndOpen(args, "long", positionService, CreatedVia.TELEGRAM);
    }
}
