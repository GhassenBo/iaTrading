package com.ghassen.cryptoai.telegram;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class OutboundQueue {

    private final LinkedBlockingQueue<SendMessage> queue = new LinkedBlockingQueue<>();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Thread worker;

    @Lazy @Autowired
    private TelegramBotListener bot;

    @PostConstruct
    public void start() {
        running.set(true);
        worker = new Thread(this::loop, "telegram-outbound");
        worker.setDaemon(true);
        worker.start();
    }

    @PreDestroy
    public void stop() {
        running.set(false);
        if (worker != null) worker.interrupt();
    }

    public boolean send(SendMessage msg) {
        return queue.offer(msg);
    }

    private void loop() {
        while (running.get()) {
            try {
                SendMessage msg = queue.take();
                try {
                    bot.execute(msg);
                } catch (TelegramApiException e) {
                    log.warn("Telegram send failed: {}", e.getMessage());
                }
                Thread.sleep(40); // ~25 messages/sec, well below Telegram 30/sec limit
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.error("Outbound queue error: {}", e.getMessage());
            }
        }
    }
}
