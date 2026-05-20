package com.ghassen.cryptoai.detector;

import java.util.Optional;

public interface OpportunityRule {

    String name();

    Optional<OpportunitySignal> evaluate(MarketContext ctx);
}
