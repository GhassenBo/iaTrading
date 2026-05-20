package com.ghassen.cryptoai.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/stream")
@RequiredArgsConstructor
public class SseController {

    private final SseService sseService;

    @GetMapping(value = "/candles", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter candles() {
        return sseService.subscribe("candles");
    }

    @GetMapping(value = "/opinions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter opinions() {
        return sseService.subscribe("opinions");
    }

    @GetMapping(value = "/alerts", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter alerts() {
        return sseService.subscribe("alerts");
    }
}
