package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.agent.AgentOrchestrator;
import com.ghassen.cryptoai.domain.Opinion;
import com.ghassen.cryptoai.domain.OpinionTrigger;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StatusHandler implements CommandHandler {

    private final AgentOrchestrator agent;

    @Override public String command() { return "status"; }
    @Override public String help() { return "/status SYMBOL - force an immediate AI analysis"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 1) return "Usage: /status SYMBOL";
        String symbol = OrderArgs.normaliseSymbol(args[0]);
        try {
            Opinion o = agent.runCycle(symbol, OpinionTrigger.SCHEDULED,
                    "Manual /status request from Telegram");
            return "Analysis done for " + symbol + " (direction=" + o.getDirection()
                    + ", conf=" + o.getConfidence() + ", alert=" + o.getAlertLevel()
                    + "). See opinion #" + o.getId() + ".";
        } catch (Exception e) {
            log.error("Status handler failed", e);
            return "Failed: " + e.getMessage();
        }
    }
}
