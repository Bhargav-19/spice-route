package com.spiceroute.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Server-Sent Events fan-out for the kitchen screens.
 *
 * SSE rather than WebSockets on purpose: the traffic only ever flows one way
 * (server -> kitchen), it is plain HTTP, and the browser reconnects on its own.
 * A WebSocket here would be a second protocol to operate for no extra ability.
 */
@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    /** Copy-on-write: many reads while broadcasting, rare writes on connect/disconnect. */
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        emitters.add(emitter);

        emitter.onCompletion(() -> removeEmitter(emitter, "completed"));
        emitter.onTimeout(() -> removeEmitter(emitter, "timed out"));
        emitter.onError(e -> {
            if (emitters.remove(emitter)) {
                log.warn("Kitchen screen stream failed. Active screens: {}", emitters.size(), e);
            }
        });

        try {
            // An immediate event so the browser flips to "connected" without waiting
            // for the first real order.
            emitter.send(SseEmitter.event().name("connected").data("kitchen-stream-open"));
            log.info("Kitchen screen connected. Active screens: {}", emitters.size());
        } catch (IOException e) {
            emitters.remove(emitter);
            log.warn("Could not initialize kitchen screen stream", e);
        }

        return emitter;
    }

    public void publish(String eventName, Object payload) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(payload));
            } catch (Exception e) {
                // A screen was closed or the network dropped. Drop it and carry on --
                // one dead client must never fail the order that triggered the event.
                if (emitters.remove(emitter)) {
                    log.warn("Kitchen screen removed after event delivery failed eventName={}",
                            eventName, e);
                }
            }
        }
    }

    public int activeScreens() {
        return emitters.size();
    }

    private void removeEmitter(SseEmitter emitter, String reason) {
        if (emitters.remove(emitter)) {
            log.info("Kitchen screen disconnected reason={} activeScreens={}",
                    reason, emitters.size());
        }
    }
}
