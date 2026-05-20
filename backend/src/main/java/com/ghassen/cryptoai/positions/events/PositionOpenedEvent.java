package com.ghassen.cryptoai.positions.events;

import com.ghassen.cryptoai.domain.Position;
import org.springframework.context.ApplicationEvent;

public class PositionOpenedEvent extends ApplicationEvent {
    private final Position position;

    public PositionOpenedEvent(Object source, Position position) {
        super(source);
        this.position = position;
    }

    public Position getPosition() { return position; }
}
