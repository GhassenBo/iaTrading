package com.ghassen.cryptoai.detector;

public enum SignalStrength {
    LOW(1), MEDIUM(2), HIGH(4);

    private final int weight;

    SignalStrength(int weight) {
        this.weight = weight;
    }

    public int getWeight() { return weight; }
}
