package com.ghassen.cryptoai.api;

import com.ghassen.cryptoai.agent.OpinionEmittedEvent;
import com.ghassen.cryptoai.agent.dto.OpinionDto;
import com.ghassen.cryptoai.alerts.AlertSentEvent;
import com.ghassen.cryptoai.alerts.dto.AlertLogDto;
import com.ghassen.cryptoai.marketdata.CandleClosedEvent;
import com.ghassen.cryptoai.marketdata.CandleDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
public class SseService {

    private final List<SseEmitter> candleEmitters = new CopyOnWriteArrayList<>();
    private final List<SseEmitter> opinionEmitters = new CopyOnWriteArrayList<>();
    private final List<SseEmitter> alertEmitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe(String channel) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        List<SseEmitter> target = switch (channel) {
            case "candles" -> candleEmitters;
            case "opinions" -> opinionEmitters;
            case "alerts" -> alertEmitters;
            default -> throw new IllegalArgumentException("unknown channel: " + channel);
        };
        target.add(emitter);
        emitter.onCompletion(() -> target.remove(emitter));
        emitter.onTimeout(() -> target.remove(emitter));
        emitter.onError(e -> target.remove(emitter));
        return emitter;
    }

    @EventListener
    public void onCandle(CandleClosedEvent e) {
        broadcast(candleEmitters, "candle", CandleDto.from(e.getCandle()));
    }

    @EventListener
    public void onOpinion(OpinionEmittedEvent e) {
        broadcast(opinionEmitters, "opinion", OpinionDto.from(e.getOpinion()));
    }

    @EventListener
    public void onAlert(AlertSentEvent e) {
        broadcast(alertEmitters, "alert", AlertLogDto.from(e.getAlert()));
    }

    private void broadcast(List<SseEmitter> emitters, String name, Object data) {
        for (SseEmitter em : emitters) {
            try {
                em.send(SseEmitter.event().name(name).data(data));
            } catch (IOException ex) {
                emitters.remove(em);
            } catch (Exception ex) {
                log.debug("SSE send failed: {}", ex.getMessage());
            }
        }
    }
}
