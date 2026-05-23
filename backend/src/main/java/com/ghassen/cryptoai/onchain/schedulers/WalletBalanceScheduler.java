package com.ghassen.cryptoai.onchain.schedulers;

import com.ghassen.cryptoai.config.AppProperties;
import com.ghassen.cryptoai.marketdata.CandleService;
import com.ghassen.cryptoai.onchain.OnchainMetricService;
import com.ghassen.cryptoai.onchain.domain.*;
import com.ghassen.cryptoai.onchain.events.OnchainSignalEvent;
import com.ghassen.cryptoai.onchain.providers.BlockstreamProvider;
import com.ghassen.cryptoai.onchain.providers.EtherscanProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class WalletBalanceScheduler {

    private final TrackedWalletRepository walletRepo;
    private final TrackedWalletEventRepository eventRepo;
    private final WhaleTransactionRepository whaleTxRepo;
    private final EtherscanProvider etherscanProvider;
    private final BlockstreamProvider blockstreamProvider;
    private final CandleService candleService;
    private final AppProperties appProperties;
    private final ApplicationEventPublisher eventPublisher;
    private final OnchainMetricService onchainMetricService;

    @Scheduled(fixedDelayString = "${onchain.wallet-poll-interval-ms:300000}", initialDelay = 120_000)
    @Transactional
    public void pollWallets() {
        List<TrackedWallet> wallets = walletRepo.findByActiveTrue();
        log.debug("WalletBalanceScheduler: polling {} active wallets", wallets.size());

        BigDecimal btcPrice = candleService.getLatestPrice("BTCUSDT");
        BigDecimal ethPrice = candleService.getLatestPrice("ETHUSDT");

        long minUsd = appProperties.getOnchain().getWalletMovementMinUsd();

        List<TrackedWallet> ethWallets = wallets.stream().filter(w -> "ETH".equals(w.getChain())).toList();
        List<TrackedWallet> btcWallets = wallets.stream().filter(w -> "BTC".equals(w.getChain())).toList();

        for (TrackedWallet wallet : ethWallets) {
            try {
                processWallet(wallet, etherscanProvider.getBalance(wallet.getAddress()), ethPrice, minUsd, "ETH");
                etherscanProvider.sleepForRateLimit();
            } catch (Exception e) {
                log.warn("Error processing ETH wallet {}: {}", wallet.getAddress(), e.getMessage());
            }
        }

        for (TrackedWallet wallet : btcWallets) {
            try {
                processWallet(wallet, blockstreamProvider.getBalance(wallet.getAddress()), btcPrice, minUsd, "BTC");
            } catch (Exception e) {
                log.warn("Error processing BTC wallet {}: {}", wallet.getAddress(), e.getMessage());
            }
        }
    }

    private void processWallet(TrackedWallet wallet, BigDecimal newBalance, BigDecimal price, long minUsd, String chain) {
        if (newBalance == null) return;

        BigDecimal oldBalance = wallet.getLastBalance();
        wallet.setLastBalance(newBalance);
        wallet.setLastCheckedAt(Instant.now());
        walletRepo.save(wallet);

        if (oldBalance == null) return;

        BigDecimal delta = newBalance.subtract(oldBalance);
        if (delta.compareTo(BigDecimal.ZERO) == 0) return;

        BigDecimal deltaUsd = price != null ? delta.multiply(price) : BigDecimal.ZERO;
        BigDecimal absDeltaUsd = deltaUsd.abs();

        if (absDeltaUsd.compareTo(BigDecimal.valueOf(minUsd)) < 0) return;

        TrackedWalletEvent event = TrackedWalletEvent.builder()
                .wallet(wallet)
                .observedAt(Instant.now())
                .balanceBefore(oldBalance)
                .balanceAfter(newBalance)
                .deltaNative(delta)
                .deltaUsd(deltaUsd)
                .relatedTxHash(UUID.randomUUID().toString())
                .build();
        eventRepo.save(event);

        String category = determineCategory(wallet, delta);
        if (absDeltaUsd.compareTo(BigDecimal.valueOf(minUsd)) >= 0) {
            WhaleTransaction whaleTx = WhaleTransaction.builder()
                    .txHash("synthetic-" + wallet.getAddress() + "-" + System.currentTimeMillis())
                    .chain(chain)
                    .symbol(chain + "USDT")
                    .amountNative(delta.abs())
                    .amountUsd(absDeltaUsd)
                    .fromAddress(delta.compareTo(BigDecimal.ZERO) < 0 ? wallet.getAddress() : "unknown")
                    .toAddress(delta.compareTo(BigDecimal.ZERO) > 0 ? wallet.getAddress() : "unknown")
                    .fromLabel(delta.compareTo(BigDecimal.ZERO) < 0 ? wallet.getLabel() : null)
                    .toLabel(delta.compareTo(BigDecimal.ZERO) > 0 ? wallet.getLabel() : null)
                    .category(category)
                    .observedAt(Instant.now())
                    .build();
            whaleTxRepo.save(whaleTx);
        }

        if (absDeltaUsd.compareTo(BigDecimal.valueOf(5_000_000)) >= 0) {
            String symbol = chain + "USDT";
            String desc = String.format("Wallet %s (%s): %.2f %s (%.0f USD)",
                    wallet.getLabel(), wallet.getEntity(), delta.doubleValue(), chain, deltaUsd.doubleValue());
            eventPublisher.publishEvent(new OnchainSignalEvent(this, symbol, desc, deltaUsd));
        }
    }

    private String determineCategory(TrackedWallet wallet, BigDecimal delta) {
        String cat = wallet.getCategory();
        boolean isExchange = cat.startsWith("exchange");
        boolean isTreasury = cat.equals("stablecoin_treasury");
        boolean isMiner = cat.equals("miner_pool");

        if (isTreasury) {
            return delta.compareTo(BigDecimal.ZERO) < 0 ? "stablecoin_treasury_out" : "stablecoin_treasury_in";
        }
        if (isMiner && delta.compareTo(BigDecimal.ZERO) < 0) {
            return "miner_to_exchange";
        }
        if (isExchange) {
            return delta.compareTo(BigDecimal.ZERO) > 0 ? "exchange_in" : "exchange_out";
        }
        return "unknown";
    }
}
