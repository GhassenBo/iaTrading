package com.ghassen.cryptoai.telegram;

import com.ghassen.cryptoai.config.AppProperties;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TelegramBotListener extends TelegramLongPollingBot {

    private final AppProperties props;
    private final Map<String, CommandHandler> handlers = new HashMap<>();
    private final TelegramSender sender;

    @Autowired
    public TelegramBotListener(AppProperties props, List<CommandHandler> handlerList, TelegramSender sender) {
        super(props.getTelegram().getBotToken() != null ? props.getTelegram().getBotToken() : "missing");
        this.props = props;
        this.sender = sender;
        for (CommandHandler h : handlerList) {
            handlers.put(h.command().toLowerCase(), h);
        }
    }

    @PostConstruct
    public void register() {
        if (props.getTelegram().getBotToken() == null || props.getTelegram().getBotToken().isBlank()
                || props.getTelegram().getBotToken().equals("missing")) {
            log.warn("Telegram bot token not configured - bot disabled");
            return;
        }
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(this);
            log.info("Telegram bot registered with {} commands", handlers.size());
        } catch (Exception e) {
            log.error("Failed to register Telegram bot: {}", e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        String u = props.getTelegram().getBotUsername();
        return u != null && !u.isBlank() ? u : "CryptoAiBot";
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (!update.hasMessage() || !update.getMessage().hasText()) return;
            long chatId = update.getMessage().getChatId();
            Long allowed = props.getTelegram().getAllowedChatId();
            if (allowed != null && allowed != 0 && chatId != allowed) {
                log.warn("Unauthorized chat {} ignored", chatId);
                return;
            }
            String text = update.getMessage().getText().trim();
            if (!text.startsWith("/")) return;

            String[] tokens = text.substring(1).split("\\s+");
            String cmd = tokens[0].toLowerCase();
            if (cmd.contains("@")) cmd = cmd.split("@")[0];
            String[] args = new String[tokens.length - 1];
            System.arraycopy(tokens, 1, args, 0, args.length);

            CommandHandler handler = handlers.get(cmd);
            String response;
            if (handler == null) {
                response = "Unknown command: " + cmd + "\nTry /help";
            } else {
                try {
                    response = handler.handle(chatId, args);
                } catch (Exception e) {
                    log.error("Handler {} failed: {}", cmd, e.getMessage());
                    response = "Error: " + e.getMessage();
                }
            }
            if (response != null && !response.isBlank()) {
                sender.sendReply(chatId, response);
            }
        } catch (Exception e) {
            log.error("Update handling failed", e);
        }
    }

    public Map<String, CommandHandler> handlers() {
        return handlers;
    }
}
