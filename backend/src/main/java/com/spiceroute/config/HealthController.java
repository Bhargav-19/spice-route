package com.spiceroute.config;

import com.spiceroute.order.OrderEventPublisher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * The first endpoint we write in episode 1 -- proof the wiring is alive before
 * a single line of business logic exists.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final OrderEventPublisher events;

    public HealthController(OrderEventPublisher events) {
        this.events = events;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", "Spice Route API",
                "status", "UP",
                "time", Instant.now().toString(),
                "kitchenScreens", events.activeScreens()
        );
    }
}
