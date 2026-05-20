package com.ghassen.cryptoai.domain;

public enum PositionEventType {
    OPENED, STOP_SET, TARGET_HIT, AGENT_SUGGESTION, CLOSED;

    public String dbValue() { return name().toLowerCase(); }
}
