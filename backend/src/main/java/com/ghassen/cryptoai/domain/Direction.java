package com.ghassen.cryptoai.domain;

public enum Direction {
    BULLISH, BEARISH, NEUTRAL;

    public String dbValue() { return name().toLowerCase(); }

    public static Direction fromString(String s) {
        if (s == null) return NEUTRAL;
        return switch (s.toLowerCase()) {
            case "bullish" -> BULLISH;
            case "bearish" -> BEARISH;
            default -> NEUTRAL;
        };
    }
}
