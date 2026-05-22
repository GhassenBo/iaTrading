package com.ghassen.cryptoai.onchain.providers;

import java.math.BigDecimal;

public interface OnchainProvider {

    String name();

    String chain();

    BigDecimal getBalance(String address);
}
