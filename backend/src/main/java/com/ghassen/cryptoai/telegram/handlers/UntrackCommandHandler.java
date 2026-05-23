package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.onchain.watchlist.TrackedWalletService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackCommandHandler implements CommandHandler {

    private final TrackedWalletService walletService;

    @Override
    public String command() { return "untrack"; }

    @Override
    public String help() { return "/untrack <address> - Stop tracking a wallet"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 1) {
            return "Usage: /untrack <address>";
        }

        String address = args[0];
        String chain = address.startsWith("0x") ? "ETH" : "BTC";

        boolean deactivated = walletService.deactivate(address, chain);
        if (deactivated) {
            return "Stopped tracking wallet `" + address + "` on " + chain;
        } else {
            return "Wallet not found: `" + address + "` on " + chain;
        }
    }
}
