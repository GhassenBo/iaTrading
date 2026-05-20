package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.alerts.MuteService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnmuteHandler implements CommandHandler {

    private final MuteService muteService;

    @Override public String command() { return "unmute"; }
    @Override public String help() { return "/unmute - re-enable alerts"; }

    @Override
    public String handle(long chatId, String[] args) {
        muteService.unmute();
        return "Alerts re-enabled";
    }
}
