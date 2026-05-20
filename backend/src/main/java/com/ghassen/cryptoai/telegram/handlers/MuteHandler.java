package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.alerts.MuteService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class MuteHandler implements CommandHandler {

    private final MuteService muteService;

    @Override public String command() { return "mute"; }
    @Override public String help() { return "/mute MINUTES - silence alerts for N minutes"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 1) return "Usage: /mute MINUTES";
        try {
            int minutes = Integer.parseInt(args[0]);
            Instant until = muteService.muteFor(Duration.ofMinutes(minutes));
            return "Muted for " + minutes + " minute(s) (until " + until + ")";
        } catch (NumberFormatException e) {
            return "Invalid number";
        }
    }
}
