package com.ghassen.cryptoai.domain;

public enum Horizon {
    SCALP, SWING, POSITION;

    public String dbValue() { return name().toLowerCase(); }

    public static Horizon fromString(String s) {
        if (s == null) return SWING;
        return switch (s.toLowerCase()) {
            case "scalp" -> SCALP;
            case "position" -> POSITION;
            default -> SWING;
        };
    }
}
