package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class SymbolsHandler implements CommandHandler {

    private final AppProperties props;
    private final CandleService candleService;

    @Override public String command() { return "symbols"; }
    @Override public String help() { return "/symbols - list watched symbols and prices"; }

    @Override
    public String handle(long chatId, String[] args) {
        StringBuilder sb = new StringBuilder("Watched symbols:\n");
        for (String s : props.getSymbols()) {
            BigDecimal p = candleService.getLatestPrice(s);
            sb.append("  ").append(s).append(": ")
                    .append(p != null && p.signum() > 0 ? p.toPlainString() : "?")
                    .append("\n");
        }
        return sb.toString();
    }
}
