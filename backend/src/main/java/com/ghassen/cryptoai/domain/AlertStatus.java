package com.ghassen.cryptoai.domain;

public enum AlertStatus {
    SENT, FAILED, SUPPRESSED;

    public String dbValue() { return name().toLowerCase(); }
}
