package com.ghassen.cryptoai.domain;

public enum CreatedVia {
    TELEGRAM, WEB;

    public String dbValue() { return name().toLowerCase(); }
}
