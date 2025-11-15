package com.stalstore.api.chats;

import com.stalstore.api.chats.dto.MessageDto;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/stream/chats")
public class ChatSseController {
    private final Map<Long, SseEmitter> dialogEmitters = new ConcurrentHashMap<>();

    @GetMapping(value = "/{dialogId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable long dialogId) {
        SseEmitter emitter = new SseEmitter(0L);
        dialogEmitters.put(dialogId, emitter);
        emitter.onCompletion(() -> dialogEmitters.remove(dialogId));
        emitter.onTimeout(() -> dialogEmitters.remove(dialogId));
        try { emitter.send(SseEmitter.event().name("init").data("ok")); } catch (IOException ignored) {}
        return emitter;
    }

    public void emitMessage(long dialogId, MessageDto message) {
        SseEmitter emitter = dialogEmitters.get(dialogId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("message").data(message));
            } catch (IOException e) {
                emitter.completeWithError(e);
                dialogEmitters.remove(dialogId);
            }
        }
    }
}








