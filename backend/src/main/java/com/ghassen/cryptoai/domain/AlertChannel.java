package com.ghassen.cryptoai.domain;

public enum AlertChannel {
    TELEGRAM, DB_ONLY;

    public String dbValue() { return name().toLowerCase(); }
}
