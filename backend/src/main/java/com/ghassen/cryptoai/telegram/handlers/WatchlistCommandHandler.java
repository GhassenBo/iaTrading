package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.watchlist.TrackedWalletService;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WatchlistCommandHandler implements CommandHandler {

    private final TrackedWalletService walletService;

    @Override
    public String command() { return "watchlist"; }

    @Override
    public String help() { return "/watchlist - List all actively tracked wallets"; }

    @Override
    public String handle(long chatId, String[] args) {
        List<TrackedWallet> wallets = walletService.findActive();
        if (wallets.isEmpty()) return "No tracked wallets. Use /track to add one.";

        Map<String, List<TrackedWallet>> byCategory = wallets.stream()
                .collect(Collectors.groupingBy(TrackedWallet::getCategory));

        StringBuilder sb = new StringBuilder("*Tracked Wallets* (" + wallets.size() + " active)\n\n");
        byCategory.forEach((cat, list) -> {
            sb.append("*").append(cat.replace("_", " ").toUpperCase()).append("*\n");
            for (TrackedWallet w : list) {
                String addr = w.getAddress();
                String shortAddr = addr.length() > 14
                        ? addr.substring(0, 8) + "..." + addr.substring(addr.length() - 6)
                        : addr;
                sb.append("  ").append(w.getChain()).append(" · ")
                  .append(w.getLabel()).append(" `").append(shortAddr).append("`\n");
            }
            sb.append("\n");
        });

        String result = sb.toString();
        return result.length() > 4000 ? result.substring(0, 3990) + "…" : result;
    }
}
