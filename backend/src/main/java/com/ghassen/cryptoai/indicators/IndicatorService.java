package com.ghassen.cryptoai.indicators;

import com.ghassen.cryptoai.domain.Candle;
import com.ghassen.cryptoai.marketdata.CandleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.ta4j.core.BarSeries;
import org.ta4j.core.BaseBarSeries;
import org.ta4j.core.indicators.ATRIndicator;
import org.ta4j.core.indicators.EMAIndicator;
import org.ta4j.core.indicators.MACDIndicator;
import org.ta4j.core.indicators.RSIIndicator;
import org.ta4j.core.indicators.SMAIndicator;
import org.ta4j.core.indicators.bollinger.BollingerBandsLowerIndicator;
import org.ta4j.core.indicators.bollinger.BollingerBandsMiddleIndicator;
import org.ta4j.core.indicators.bollinger.BollingerBandsUpperIndicator;
import org.ta4j.core.indicators.helpers.ClosePriceIndicator;
import org.ta4j.core.indicators.helpers.VolumeIndicator;
import org.ta4j.core.indicators.statistics.StandardDeviationIndicator;
import org.ta4j.core.num.DecimalNum;
import org.ta4j.core.num.Num;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndicatorService {

    private final CandleService candleService;

    public IndicatorSnapshot compute(String symbol, String timeframe) {
        List<Candle> candles = candleService.getRecentCandles(symbol, timeframe, 250);
        if (candles.size() < 30) {
            log.debug("Not enough candles for indicators: {} {} ({} candles)", symbol, timeframe, candles.size());
            return null;
        }
        return computeFromCandles(symbol, timeframe, candles);
    }

    public IndicatorSnapshot computeFromCandles(String symbol, String timeframe, List<Candle> candles) {
        BarSeries series = buildSeries(symbol + "-" + timeframe, candles, timeframe);
        int lastIdx = series.getEndIndex();
        if (lastIdx < 30) return null;

        ClosePriceIndicator close = new ClosePriceIndicator(series);
        VolumeIndicator volume = new VolumeIndicator(series);

        RSIIndicator rsi = new RSIIndicator(close, 14);

        MACDIndicator macd = new MACDIndicator(close, 12, 26);
        EMAIndicator macdSignal = new EMAIndicator(macd, 9);

        SMAIndicator bbMiddleSma = new SMAIndicator(close, 20);
        StandardDeviationIndicator std = new StandardDeviationIndicator(close, 20);
        BollingerBandsMiddleIndicator bbMiddle = new BollingerBandsMiddleIndicator(bbMiddleSma);
        BollingerBandsUpperIndicator bbUpper = new BollingerBandsUpperIndicator(bbMiddle, std, DecimalNum.valueOf(2));
        BollingerBandsLowerIndicator bbLower = new BollingerBandsLowerIndicator(bbMiddle, std, DecimalNum.valueOf(2));

        ATRIndicator atr = new ATRIndicator(series, 14);

        SMAIndicator sma50 = new SMAIndicator(close, 50);
        SMAIndicator sma200 = new SMAIndicator(close, 200);
        EMAIndicator ema21 = new EMAIndicator(close, 21);

        SMAIndicator avgVolume = new SMAIndicator(volume, 20);

        BigDecimal sma50Val = toBD(sma50.getValue(lastIdx));
        BigDecimal sma200Val = lastIdx >= 200 ? toBD(sma200.getValue(lastIdx)) : null;
        BigDecimal sma50Prev = lastIdx > 0 ? toBD(sma50.getValue(lastIdx - 1)) : null;
        BigDecimal sma200Prev = lastIdx > 200 ? toBD(sma200.getValue(lastIdx - 1)) : null;

        boolean golden = false, death = false;
        if (sma50Val != null && sma200Val != null && sma50Prev != null && sma200Prev != null) {
            golden = sma50Val.compareTo(sma200Val) > 0 && sma50Prev.compareTo(sma200Prev) <= 0;
            death  = sma50Val.compareTo(sma200Val) < 0 && sma50Prev.compareTo(sma200Prev) >= 0;
        }

        BigDecimal vol20 = toBD(avgVolume.getValue(lastIdx));
        BigDecimal currentVol = toBD(volume.getValue(lastIdx));
        BigDecimal relVol = (vol20 != null && vol20.signum() > 0 && currentVol != null)
                ? currentVol.divide(vol20, 4, RoundingMode.HALF_UP) : BigDecimal.ONE;

        return IndicatorSnapshot.builder()
                .symbol(symbol)
                .timeframe(timeframe)
                .time(candles.get(candles.size() - 1).getTime())
                .latestClose(toBD(close.getValue(lastIdx)))
                .latestVolume(currentVol)
                .rsi(toBD(rsi.getValue(lastIdx)))
                .rsiPrev(lastIdx > 0 ? toBD(rsi.getValue(lastIdx - 1)) : null)
                .macdValue(toBD(macd.getValue(lastIdx)))
                .macdSignal(toBD(macdSignal.getValue(lastIdx)))
                .macdHistogram(subtract(macd.getValue(lastIdx), macdSignal.getValue(lastIdx)))
                .bbUpper(toBD(bbUpper.getValue(lastIdx)))
                .bbMiddle(toBD(bbMiddle.getValue(lastIdx)))
                .bbLower(toBD(bbLower.getValue(lastIdx)))
                .atr(toBD(atr.getValue(lastIdx)))
                .sma50(sma50Val)
                .sma200(sma200Val)
                .ema21(toBD(ema21.getValue(lastIdx)))
                .avgVolume20(vol20)
                .relativeVolume(relVol)
                .goldenCross(golden)
                .deathCross(death)
                .build();
    }

    public Map<String, IndicatorSnapshot> computeAllTimeframes(String symbol, List<String> timeframes) {
        Map<String, IndicatorSnapshot> result = new HashMap<>();
        for (String tf : timeframes) {
            IndicatorSnapshot snap = compute(symbol, tf);
            if (snap != null) result.put(tf, snap);
        }
        return result;
    }

    private BarSeries buildSeries(String name, List<Candle> candles, String timeframe) {
        Duration period = parseTimeframe(timeframe);
        BarSeries series = new BaseBarSeries(name);
        for (Candle c : candles) {
            try {
                series.addBar(period,
                        c.getTime().plus(period).atZone(ZoneOffset.UTC),
                        DecimalNum.valueOf(c.getOpen()),
                        DecimalNum.valueOf(c.getHigh()),
                        DecimalNum.valueOf(c.getLow()),
                        DecimalNum.valueOf(c.getClose()),
                        DecimalNum.valueOf(c.getVolume()));
            } catch (Exception ignored) {
                // Skip duplicates / out-of-order bars
            }
        }
        return series;
    }

    private Duration parseTimeframe(String tf) {
        return switch (tf) {
            case "1m" -> Duration.ofMinutes(1);
            case "5m" -> Duration.ofMinutes(5);
            case "15m" -> Duration.ofMinutes(15);
            case "30m" -> Duration.ofMinutes(30);
            case "1h" -> Duration.ofHours(1);
            case "4h" -> Duration.ofHours(4);
            case "1d" -> Duration.ofDays(1);
            default -> Duration.ofHours(1);
        };
    }

    private BigDecimal toBD(Num n) {
        if (n == null || n.isNaN()) return null;
        return new BigDecimal(n.toString());
    }

    private BigDecimal subtract(Num a, Num b) {
        if (a == null || b == null || a.isNaN() || b.isNaN()) return null;
        return new BigDecimal(a.toString()).subtract(new BigDecimal(b.toString()));
    }
}
