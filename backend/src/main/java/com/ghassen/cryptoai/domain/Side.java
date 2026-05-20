package com.ghassen.cryptoai.domain;

public enum Side {
    LONG, SHORT;

    public String dbValue() { return name().toLowerCase(); }

    public static Side fromString(String s) {
        if (s == null) return null;
        return Side.valueOf(s.toUpperCase());
    }
}
