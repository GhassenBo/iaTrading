package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.telegram.CommandHandler;
import org.springframework.stereotype.Component;

@Component
public class StartHandler implements CommandHandler {
    @Override public String command() { return "start"; }
    @Override public String help() { return "/start - greet"; }

    @Override
    public String handle(long chatId, String[] args) {
        return """
                Hi! I'm your Crypto AI copilot.
                I watch the market 24/7, track your positions and notify you.

                Common commands:
                /positions  - list open positions
                /status BTC - force an analysis cycle
                /buy BTC <price> <qty> stop=X tp=Y
                /help       - all commands

                Telegram chat id authorised: yes
                """;
    }
}
