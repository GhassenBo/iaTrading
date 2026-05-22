package com.ghassen.cryptoai.onchain.domain;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

public class OnchainMetricId implements Serializable {

    private String symbol;
    private String metric;
    private Instant time;

    public OnchainMetricId() {}

    public OnchainMetricId(String symbol, String metric, Instant time) {
        this.symbol = symbol;
        this.metric = metric;
        this.time = time;
    }

    public String getSymbol() { return symbol; }
    public String getMetric() { return metric; }
    public Instant getTime() { return time; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setMetric(String metric) { this.metric = metric; }
    public void setTime(Instant time) { this.time = time; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OnchainMetricId that)) return false;
        return Objects.equals(symbol, that.symbol)
                && Objects.equals(metric, that.metric)
                && Objects.equals(time, that.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol, metric, time);
    }
}
