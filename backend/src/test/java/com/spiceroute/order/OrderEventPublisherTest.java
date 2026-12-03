package com.spiceroute.order;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OrderEventPublisherTest {

    @Test
    void subscribeTracksScreensAndPublishSendsEvents() {
        OrderEventPublisher publisher = new OrderEventPublisher();

        assertEquals(0, publisher.activeScreens());
        SseEmitter emitter = publisher.subscribe();

        assertNotNull(emitter);
        assertEquals(1, publisher.activeScreens());
        publisher.publish("order-placed", 42L);
        emitter.complete();
        publisher.publish("order-updated", 42L);
    }

    @Test
    void controllerOpensKitchenEventStream() {
        OrderEventPublisher publisher = new OrderEventPublisher();
        OrderController controller = new OrderController(null, publisher);

        assertNotNull(controller.stream());
        assertEquals(1, publisher.activeScreens());
    }
}
