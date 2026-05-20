package com.ghassen.cryptoai.marketdata;

import com.ghassen.cryptoai.domain.Candle;
import org.springframework.context.ApplicationEvent;

public class CandleClosedEvent extends ApplicationEvent {

    private final Candle candle;

    public CandleClosedEvent(Object source, Candle candle) {
        super(source);
        this.candle = candle;
    }

    public Candle getCandle() {
        return candle;
    }

    public String getSymbol() {
        return candle.getSymbol();
    }

    public String getTimeframe() {
        return candle.getTimeframe();
    }
}
