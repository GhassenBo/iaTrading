package com.ghassen.cryptoai.domain;

public enum PositionStatus {
    OPEN, CLOSED;

    public String dbValue() { return name().toLowerCase(); }
}
