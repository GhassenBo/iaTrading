package com.ghassen.cryptoai.domain;

public enum OpinionTrigger {
    SCHEDULED, OPPORTUNITY_DETECTOR;

    public String dbValue() { return name().toLowerCase(); }
}
