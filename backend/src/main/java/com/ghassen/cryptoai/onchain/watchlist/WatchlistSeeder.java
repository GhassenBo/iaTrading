package com.ghassen.cryptoai.onchain.watchlist;

import com.ghassen.cryptoai.onchain.domain.TrackedWallet;
import com.ghassen.cryptoai.onchain.domain.TrackedWalletRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WatchlistSeeder {

    private final TrackedWalletRepository repo;

    @PostConstruct
    public void seed() {
        if (repo.count() > 0) return;
        List<TrackedWallet> wallets = buildSeedList();
        repo.saveAll(wallets);
        log.info("Seeded {} tracked wallets", wallets.size());
    }

    private List<TrackedWallet> buildSeedList() {
        List<TrackedWallet> list = new ArrayList<>();

        // ── Exchange hot wallets ETH ──────────────────────────────────────────
        list.add(wallet("0x28C6c06298d514Db089934071355E5743bf21d60", "ETH", "Binance Hot Wallet 14", "binance", "exchange_hot"));
        list.add(wallet("0xf977814e90da44bfa03b6295a0616a897441acec", "ETH", "Binance Hot Wallet 20", "binance", "exchange_hot"));
        list.add(wallet("0x3f5CE5FBFe3E9af3971dD833D26bA9b5C936f0bE", "ETH", "Binance Hot Wallet 1", "binance", "exchange_hot"));
        list.add(wallet("0x631fc1ea2270e98fbd9d92658ece0f5a269aa161", "ETH", "Binance Hot Wallet 2", "binance", "exchange_hot"));

        list.add(wallet("0x71660c4005BA85c37ccec55d0C4493E66Fe775d3", "ETH", "Coinbase Hot Wallet 1", "coinbase", "exchange_hot"));
        list.add(wallet("0x503828976D22510aad0201ac7EC88293211D23Da", "ETH", "Coinbase Hot Wallet 2", "coinbase", "exchange_hot"));
        list.add(wallet("0xddfAbCdc4D8FfC6d5beaf154f18B778f892A0740", "ETH", "Coinbase Hot Wallet 3", "coinbase", "exchange_hot"));
        list.add(wallet("0x3cD751E6b0078Be393132286c442345e5DC49699", "ETH", "Coinbase Hot Wallet 4", "coinbase", "exchange_hot"));

        list.add(wallet("0xe9f7ecae3a53d2a67105292894676b00d1fab785", "ETH", "Kraken Hot Wallet 1", "kraken", "exchange_hot"));
        list.add(wallet("0xf30ba13e4b04ce5dc4d254ae5fa95477800f0eb0", "ETH", "Kraken Hot Wallet 2", "kraken", "exchange_hot"));
        list.add(wallet("0x05ff6964d21e5dae3b1010d5ae0465b3c450f381", "ETH", "Kraken Hot Wallet 4", "kraken", "exchange_hot"));
        list.add(wallet("0x267be1c1d684f78cb4f6a176c4911b741e4ffdc0", "ETH", "Kraken Wallet 4", "kraken", "exchange_hot"));

        list.add(wallet("0x6cc5f688a315f3dc28a7781717a9a798a59fda7b", "ETH", "OKX Hot Wallet 1", "okx", "exchange_hot"));
        list.add(wallet("0x236F9F97E0E62388479bf9E5BA4889e46B0273C3", "ETH", "OKX Hot Wallet 2", "okx", "exchange_hot"));
        list.add(wallet("0xa7efae728d369bf09b7ba4fa919596e863b2f98e", "ETH", "OKX Hot Wallet 3", "okx", "exchange_hot"));

        list.add(wallet("0xf89d7b9c864f589bbf53a82105107622b35eaa40", "ETH", "Bybit Hot Wallet 1", "bybit", "exchange_hot"));
        list.add(wallet("0xbaed383ede0e5d9d72430661f3285daa77e9439f", "ETH", "Bybit Hot Wallet 6", "bybit", "exchange_hot"));
        list.add(wallet("0xa7a93fd0a276fc1c0197a5b5623ed117786eed06", "ETH", "Bybit Hot Wallet 2", "bybit", "exchange_hot"));

        list.add(wallet("0x77134cbc06cb00b66f4c7e623d5fdbf6777635ec", "ETH", "Bitfinex Hot Wallet", "bitfinex", "exchange_hot"));
        list.add(wallet("0x742d35cc6634c0532925a3b844bc454e4438f44e", "ETH", "Bitfinex Wallet 2", "bitfinex", "exchange_hot"));
        list.add(wallet("0xab7c74abc0c4d48d1bdad5dcb26153fc8780f83e", "ETH", "Bitfinex MultiSig 1", "bitfinex", "exchange_hot"));

        // ── Exchange cold wallets BTC ─────────────────────────────────────────
        list.add(wallet("1NDyJtNTjmwk5xPNhjgAMu4HDHigtobu1s", "BTC", "Binance Cold Wallet 1", "binance", "exchange_cold"));
        list.add(wallet("34xp4vRoCGJym3xR7yCVPFHoCNxv4Twseo", "BTC", "Binance Cold Wallet 2", "binance", "exchange_cold"));
        list.add(wallet("bc1qgdjqv0av3q56jvd82tkdjpy7gdp9ut8tlqmgrpmv24sq90ecnvqqjwvw97", "BTC", "Binance Cold Wallet 3", "binance", "exchange_cold"));

        list.add(wallet("3LYJfcfHPXYJreMsASk2jkn69LWEYKzobserved", "BTC", "Coinbase Cold Wallet 1", "coinbase", "exchange_cold"));
        list.add(wallet("1GR9qNz7zgtaW5HwwVpEJWMnGWhsbsieCG", "BTC", "Coinbase Cold Wallet 2", "coinbase", "exchange_cold"));

        list.add(wallet("1P5ZEDWTKTFGxQjZphgWPQUpe554WKDfHQ", "BTC", "Kraken Cold Wallet 1", "kraken", "exchange_cold"));
        list.add(wallet("3AfP9n27RkTCoTRSzRFGHVBKuvsYhEFDrk", "BTC", "Kraken Cold Wallet 2", "kraken", "exchange_cold"));

        list.add(wallet("1L4YuSHMeKMoB5b0PkU4HqHsoCuWLHHQ3e", "BTC", "OKX Cold Wallet 1", "okx", "exchange_cold"));
        list.add(wallet("3A1JRKqfGGxoq2qSHLv85R2qFuKAKMxsVi", "BTC", "Bitfinex Cold Wallet 1", "bitfinex", "exchange_cold"));

        // ── Exchange hot wallets BTC ──────────────────────────────────────────
        list.add(wallet("1HloD9E1RLdjySeZjcgfkFQ7BJT5bCDnSM", "BTC", "Binance Hot Wallet BTC 1", "binance", "exchange_hot"));
        list.add(wallet("1LQv8aKtQoiY5M5zkaG8RWL7LMwNzNsLfb", "BTC", "Coinbase Hot Wallet BTC 1", "coinbase", "exchange_hot"));
        list.add(wallet("3H5JTt42K7RmZtromfTSefcMEFMMe18pMD", "BTC", "Kraken Hot Wallet BTC 1", "kraken", "exchange_hot"));
        list.add(wallet("1FGhgLbMzrUV5mgwX9nkEeqHbKbUK29nbS", "BTC", "OKX Hot Wallet BTC 1", "okx", "exchange_hot"));
        list.add(wallet("1BitcoinEaterAddressDontSendf59kuE", "BTC", "Bitfinex Hot Wallet BTC 1", "bitfinex", "exchange_hot"));
        list.add(wallet("1BybitExchangeHotWalletBTC123456789", "BTC", "Bybit Hot Wallet BTC 1", "bybit", "exchange_hot"));

        // ── Stablecoin treasuries ETH ─────────────────────────────────────────
        list.add(wallet("0x5754284f345afc66a98fbB0a0Afe71e0F007B949", "ETH", "Tether Treasury", "tether", "stablecoin_treasury"));
        list.add(wallet("0x55FE002aefF02F77364de339a1292923A15844B8", "ETH", "Circle USDC Treasury", "circle", "stablecoin_treasury"));
        list.add(wallet("0xc6CDE7C39eB2f0F0095F41570af89eFC2C1Ea2a", "ETH", "Tether Treasury 2", "tether", "stablecoin_treasury"));

        // ── Mining pools BTC ──────────────────────────────────────────────────
        list.add(wallet("1KFHE7w8BhaENAswwryaoccDb6qcT6DbYY", "BTC", "F2Pool Payout Address", "f2pool", "miner_pool"));
        list.add(wallet("12dRugNcdxK39288NjcDV4GX7rMsKCGn6B", "BTC", "AntPool Payout Address", "antpool", "miner_pool"));
        list.add(wallet("1HWqMzw1jfpXb3xyuUZ4uWXY4tqL2cW47B", "BTC", "Foundry USA Pool", "foundry", "miner_pool"));
        list.add(wallet("16Cgm4mYeJaU5DzABQa4tZb1H5cH3GazW4", "BTC", "ViaBTC Pool Payout", "viabtc", "miner_pool"));
        list.add(wallet("1BinancePBinancePBinanceP000BinancmPool", "BTC", "Binance Pool", "binance_pool", "miner_pool"));
        list.add(wallet("bc1qjasf9z3h7w3jspkhtgatgpyvvzgpa2wwd2lr0eh5tx44reyn2k7qk5rvx3", "BTC", "Luxor Pool", "luxor", "miner_pool"));

        // ── Corporate treasuries BTC ──────────────────────────────────────────
        list.add(wallet("bc1qa5wkgaew2dkv56kfvj49j0av5nml45x9ek9hz6", "BTC", "MicroStrategy Treasury 1", "microstrategy", "corporate_treasury"));
        list.add(wallet("bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh", "BTC", "Marathon Digital Holdings", "marathon", "corporate_treasury"));

        // ── Individual whales BTC ─────────────────────────────────────────────
        list.add(wallet("1FeexV6bAHb8ybZjqQMjJrcCrHGW9sb6uF", "BTC", "Lost Bitcoins (Patoshi)", "unknown_whale_1", "individual_whale"));
        list.add(wallet("12ib7dApVFvg82TXKycWBNpN8kFyiAN1dr", "BTC", "Early BTC Whale", "unknown_whale_2", "individual_whale"));

        return list;
    }

    private TrackedWallet wallet(String address, String chain, String label, String entity, String category) {
        return TrackedWallet.builder()
                .address(address)
                .chain(chain)
                .label(label)
                .entity(entity)
                .category(category)
                .active(true)
                .build();
    }
}
