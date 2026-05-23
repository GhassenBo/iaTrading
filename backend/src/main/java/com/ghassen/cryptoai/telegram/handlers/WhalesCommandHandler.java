package com.ghassen.cryptoai.telegram.handlers;

import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import com.ghassen.cryptoai.onchain.domain.WhaleTransactionRepository;
import com.ghassen.cryptoai.telegram.CommandHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WhalesCommandHandler implements CommandHandler {

    private final WhaleTransactionRepository whaleTxRepo;

    @Override
    public String command() { return "whales"; }

    @Override
    public String help() { return "/whales [hours] - List largest whale transactions (default 24h)"; }

    @Override
    public String handle(long chatId, String[] args) {
        int hours = 24;
        if (args.length > 0) {
            try {
                hours = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        Instant since = Instant.now().minusSeconds((long) hours * 3600);
        List<WhaleTransaction> txs = whaleTxRepo.findByObservedAtAfterOrderByObservedAtDesc(since)
                .stream()
                .sorted(Comparator.comparing(WhaleTransaction::getAmountUsd).reversed())
                .limit(10)
                .toList();

        if (txs.isEmpty()) {
            return "No whale transactions found in the last " + hours + "h.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("*Top Whale Transactions (").append(hours).append("h)*\n\n");
        for (int i = 0; i < txs.size(); i++) {
            WhaleTransaction tx = txs.get(i);
            sb.append(i + 1).append(". *$")
                    .append(String.format("%.0f", tx.getAmountUsd().doubleValue() / 1_000_000))
                    .append("M* ").append(tx.getSymbol()).append(" — ")
                    .append(tx.getCategory()).append("\n");
            sb.append("   ").append(nullSafe(tx.getFromLabel())).append(" → ").append(nullSafe(tx.getToLabel())).append("\n");
        }
        return sb.toString();
    }

    private String nullSafe(String s) {
        return s != null ? s : "unknown";
    }
}
