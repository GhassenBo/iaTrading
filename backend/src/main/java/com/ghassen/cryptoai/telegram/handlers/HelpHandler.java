package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.telegram.CommandHandler;
import com.ghassen.cryptoai.telegram.TelegramBotListener;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class HelpHandler implements CommandHandler {

    @Lazy @Autowired
    private TelegramBotListener bot;

    @Override public String command() { return "help"; }
    @Override public String help() { return "/help - this list"; }

    @Override
    public String handle(long chatId, String[] args) {
        List<String> lines = bot.handlers().values().stream()
                .map(CommandHandler::help)
                .sorted()
                .collect(Collectors.toList());
        return "Commands:\n" + String.join("\n", lines);
    }
}
