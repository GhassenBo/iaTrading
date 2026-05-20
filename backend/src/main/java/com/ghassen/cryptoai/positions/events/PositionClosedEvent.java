package com.ghassen.cryptoai.positions.events;

import com.ghassen.cryptoai.domain.Position;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

public class PositionClosedEvent extends ApplicationEvent {
    private final Position position;
    private final BigDecimal realizedPnl;

    public PositionClosedEvent(Object source, Position position, BigDecimal realizedPnl) {
        super(source);
        this.position = position;
        this.realizedPnl = realizedPnl;
    }

    public Position getPosition() { return position; }
    public BigDecimal getRealizedPnl() { return realizedPnl; }
}
