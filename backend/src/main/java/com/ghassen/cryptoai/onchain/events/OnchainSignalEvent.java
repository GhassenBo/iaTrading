package com.ghassen.cryptoai.onchain.events;

import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

public class OnchainSignalEvent extends ApplicationEvent {

    private final String symbol;
    private final String description;
    private final BigDecimal deltaUsd;

    public OnchainSignalEvent(Object source, String symbol, String description, BigDecimal deltaUsd) {
        super(source);
        this.symbol = symbol;
        this.description = description;
        this.deltaUsd = deltaUsd;
    }

    public String getSymbol() { return symbol; }

    public String getDescription() { return description; }

    public BigDecimal getDeltaUsd() { return deltaUsd; }
}
