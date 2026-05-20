package com.ghassen.cryptoai.domain;

public enum AlertLevel {
    INFO, SIGNAL, ACTION;

    public String dbValue() { return name().toLowerCase(); }

    public static AlertLevel fromString(String s) {
        if (s == null) return INFO;
        return switch (s.toLowerCase()) {
            case "action" -> ACTION;
            case "signal" -> SIGNAL;
            default -> INFO;
        };
    }
}
