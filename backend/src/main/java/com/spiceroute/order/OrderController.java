package com.spiceroute.order;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;
    private final OrderEventPublisher events;

    public OrderController(OrderService service, OrderEventPublisher events) {
        this.service = service;
        this.events = events;
    }

    /** POST /api/orders -- 201 Created, because a new resource now exists. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodOrder place(@Valid @RequestBody CreateOrderRequest request) {
        return service.place(request);
    }

    /** GET /api/orders/active -- what the kitchen still has to cook. */
    @GetMapping("/active")
    public List<FoodOrder> active() {
        return service.activeTickets();
    }

    @GetMapping
    public List<FoodOrder> history() {
        return service.history();
    }

    /** GET /api/orders/cancelled/count -- number of orders cancelled so far. */
    @GetMapping("/cancelled/count")
    public Map<String, Long> cancelledCount() {
        return Map.of("count", service.cancelledOrderCount());
    }

    /** PATCH, not PUT: we are changing one field, not replacing the order. */
    @PatchMapping("/{id}/status/{status}")
    public FoodOrder advance(@PathVariable Long id, @PathVariable OrderStatus status) {
        return service.advance(id, status);
    }

    /**
     * DELETE /api/orders/{id} -- cancel an order.
     *
     * 204 No Content, not 200: the ticket is removed from active work, and
     * there is no response body for the client to parse.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        service.cancel(id);
    }

    /**
     * GET /api/orders/stream -- the long-lived connection the kitchen holds open.
     * text/event-stream tells the browser to use its built-in EventSource parser.
     */
    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return events.subscribe();
    }
}
