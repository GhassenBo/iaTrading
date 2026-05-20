package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.domain.CreatedVia;
import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.positions.PositionService;
import com.ghassen.cryptoai.positions.dto.OpenPositionRequest;

import java.math.BigDecimal;

final class OrderArgs {

    private OrderArgs() {}

    static String parseAndOpen(String[] args, String side, PositionService service, CreatedVia via) {
        if (args.length < 3) {
            return "Usage: /%s SYMBOL PRICE QTY [stop=X] [tp=Y]\nExample: /%s BTC 67200 0.05 stop=64000 tp=72000"
                    .formatted("long".equals(side) ? "buy" : "sell", "long".equals(side) ? "buy" : "sell");
        }
        try {
            String symbol = normaliseSymbol(args[0]);
            BigDecimal price = new BigDecimal(args[1]);
            BigDecimal qty = new BigDecimal(args[2]);
            BigDecimal stop = null, tp = null;
            StringBuilder notes = new StringBuilder();
            for (int i = 3; i < args.length; i++) {
                String token = args[i];
                if (token.startsWith("stop=")) stop = new BigDecimal(token.substring(5));
                else if (token.startsWith("tp=")) tp = new BigDecimal(token.substring(3));
                else if (token.startsWith("notes=")) notes.append(token.substring(6)).append(" ");
                else notes.append(token).append(" ");
            }
            Position p = service.openPosition(new OpenPositionRequest(
                    symbol, side, price, qty, stop, tp,
                    notes.length() > 0 ? notes.toString().trim() : null,
                    via
            ));
            return "Opened position #%d %s %s @ %s qty=%s%s%s".formatted(
                    p.getId(), symbol, side.toUpperCase(), price, qty,
                    stop != null ? "\nStop: " + stop : "",
                    tp != null ? "\nTarget: " + tp : ""
            );
        } catch (NumberFormatException e) {
            return "Invalid number: " + e.getMessage();
        } catch (Exception e) {
            return "Failed: " + e.getMessage();
        }
    }

    static String normaliseSymbol(String input) {
        String s = input.toUpperCase();
        if (!s.endsWith("USDT") && !s.endsWith("BUSD") && !s.endsWith("USD")) {
            s = s + "USDT";
        }
        return s;
    }
}
