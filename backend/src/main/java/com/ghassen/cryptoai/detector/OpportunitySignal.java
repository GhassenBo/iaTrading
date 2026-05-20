package com.ghassen.cryptoai.detector;

import java.util.Map;

public record OpportunitySignal(
        String ruleName,
        SignalStrength strength,
        String description,
        Map<String, Object> details
) {}
