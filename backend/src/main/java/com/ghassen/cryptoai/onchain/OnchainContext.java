package com.ghassen.cryptoai.onchain;

import com.ghassen.cryptoai.onchain.domain.WhaleTransaction;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class OnchainContext {

    private BigDecimal btcNetflow1h;
    private BigDecimal btcNetflow24h;
    private BigDecimal ethNetflow1h;
    private BigDecimal ethNetflow24h;
    private BigDecimal usdtSupplyChange24h;
    private BigDecimal usdcSupplyChange24h;
    private BigDecimal stablecoinToExchanges24h;
    private BigDecimal minerOutflow24h;
    private Integer mempoolPendingCount;
    private BigDecimal mempoolPendingValueBtc;
    private List<WhaleTransaction> recentWhales;
    private Instant lastUpdated;
}
