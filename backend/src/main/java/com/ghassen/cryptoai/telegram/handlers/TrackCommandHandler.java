package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.watchlist.TrackedWalletService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackCommandHandler implements CommandHandler {

    private final TrackedWalletService walletService;

    @Override
    public String command() { return "track"; }

    @Override
    public String help() { return "/track <address> <label> <category> - Track a new wallet address"; }

    @Override
    public String handle(long chatId, String[] args) {
        if (args.length < 3) {
            return "Usage: /track <address> <label> <category>\n" +
                    "Categories: exchange_hot, exchange_cold, stablecoin_treasury, corporate_treasury, fund, miner_pool, individual_whale";
        }

        String address = args[0];
        String label = args[1];
        String category = args[2];
        String chain = address.startsWith("0x") ? "ETH" : "BTC";

        String entity = label.toLowerCase().replaceAll("[^a-z0-9_]", "_");

        try {
            TrackedWallet wallet = walletService.addWallet(address, chain, label, entity, category);
            return String.format("Now tracking %s wallet *%s* (%s)\nAddress: `%s`",
                    chain, label, category, address);
        } catch (Exception e) {
            return "Failed to add wallet: " + e.getMessage();
        }
    }
}
