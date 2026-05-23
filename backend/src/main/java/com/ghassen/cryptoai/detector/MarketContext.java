package com.ghassen.cryptoai.detector;

import com.ghassen.cryptoai.domain.Candle;
import com.ghassen.cryptoai.domain.NewsItem;
import com.ghassen.cryptoai.domain.Position;
import com.ghassen.cryptoai.indicators.IndicatorSnapshot;
import com.ghassen.cryptoai.onchain.OnchainContext;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class MarketContext {
    private String symbol;
    private BigDecimal currentPrice;
    private Map<String, IndicatorSnapshot> indicators;
    private Map<String, List<Candle>> recentCandles;
    private List<Position> openPositions;
    private List<NewsItem> recentNews;
    private BigDecimal fundingRate;
    private OnchainContext onchainContext;
}
