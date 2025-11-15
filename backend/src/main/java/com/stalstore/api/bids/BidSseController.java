package com.stalstore.api.bids;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/stream/bids")
public class BidSseController {
    private final Map<Long, SseEmitter> lotEmitters = new ConcurrentHashMap<>();

    @GetMapping(value = "/{lotId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable long lotId) {
        SseEmitter emitter = new SseEmitter(0L);
        lotEmitters.put(lotId, emitter);
        emitter.onCompletion(() -> lotEmitters.remove(lotId));
        emitter.onTimeout(() -> lotEmitters.remove(lotId));
        try { emitter.send(SseEmitter.event().name("init").data("ok")); } catch (IOException ignored) {}
        return emitter;
    }

    public void emitBid(long lotId, BidDto bid) {
        SseEmitter emitter = lotEmitters.get(lotId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("bid").data(bid));
            } catch (IOException e) {
                emitter.completeWithError(e);
                lotEmitters.remove(lotId);
            }
        }
    }
}








