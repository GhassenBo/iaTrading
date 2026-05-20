package com.ghassen.cryptoai.agent;

import com.ghassen.cryptoai.domain.Opinion;
import org.springframework.context.ApplicationEvent;

public class OpinionEmittedEvent extends ApplicationEvent {
    private final Opinion opinion;

    public OpinionEmittedEvent(Object source, Opinion opinion) {
        super(source);
        this.opinion = opinion;
    }

    public Opinion getOpinion() { return opinion; }
}
