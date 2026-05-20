package com.ghassen.cryptoai.alerts;

import com.ghassen.cryptoai.domain.AlertLog;
import org.springframework.context.ApplicationEvent;

public class AlertSentEvent extends ApplicationEvent {
    private final AlertLog alert;

    public AlertSentEvent(Object source, AlertLog alert) {
        super(source);
        this.alert = alert;
    }

    public AlertLog getAlert() { return alert; }
}
