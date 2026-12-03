package com.spiceroute.order;

import com.spiceroute.menu.MenuItem;
import com.spiceroute.menu.MenuItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * The business rules live here, not in the controller. The controller's job is
 * HTTP: parse, delegate, choose a status code. This class decides what an order
 * actually is.
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final FoodOrderRepository orders;
    private final MenuItemRepository menu;
    private final OrderEventPublisher events;

    public OrderService(FoodOrderRepository orders,
                        MenuItemRepository menu,
                        OrderEventPublisher events) {
        this.orders = orders;
        this.menu = menu;
        this.events = events;
    }

    /**
     * Turn a request into a ticket.
     *
     * Every price is looked up server-side from the menu table. The request only
     * supplied ids and quantities, so there is nothing for a tampered client to
     * lie about.
     */
    @Transactional
    public FoodOrder place(CreateOrderRequest request) {
        FoodOrder order = new FoodOrder(request.customerName().trim(), request.tableNumber());

        for (CreateOrderRequest.Line line : request.items()) {
            MenuItem item = menu.findById(line.menuItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            NOT_FOUND, "No menu item with id " + line.menuItemId()));

            if (!item.isAvailable()) {
                throw new ResponseStatusException(
                        BAD_REQUEST, item.getName() + " is sold out");
            }

            order.addLine(new OrderLine(
                    item.getId(),
                    item.getName(),
                    item.getEmoji(),
                    item.getPrice(),   // server-side price, always
                    line.quantity()
            ));
        }

        FoodOrder saved = orders.save(order);

        // The kitchen finds out the moment the row is committed.
        events.publish("order-placed", saved);
        log.info("Order placed orderId={} tableNumber={} itemCount={}",
                saved.getId(), saved.getTableNumber(), saved.getItemCount());
        return saved;
    }

    @Transactional
    public FoodOrder advance(Long orderId, OrderStatus next) {
        FoodOrder order = orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "No order with id " + orderId));

        if (next == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "Use DELETE /api/orders/" + orderId + " to cancel an order");
        }

        if (next.ordinal() < order.getStatus().ordinal()) {
            throw new ResponseStatusException(BAD_REQUEST,
                    "Cannot move an order backwards: " + order.getStatus() + " -> " + next);
        }

        OrderStatus previous = order.getStatus();
        order.setStatus(next);
        FoodOrder saved = orders.save(order);
        events.publish("order-updated", saved);
        log.info("Order status changed orderId={} previousStatus={} newStatus={}",
                saved.getId(), previous, next);
        return saved;
    }

    /**
     * Mark an order cancelled while retaining it in history.
     *
     * Only while it is still waiting: once the kitchen has started cooking,
     * the food exists and somebody is paying for it. That rule lives here
     * rather than in the front end, because a rule the client enforces is a
     * rule anyone can skip.
     */
    @Transactional
    public void cancel(Long orderId) {
        FoodOrder order = orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "No order with id " + orderId));

        if (order.getStatus() != OrderStatus.PLACED) {
            log.warn("Order cancellation rejected orderId={} status={}",
                    orderId, order.getStatus());
            throw new ResponseStatusException(CONFLICT,
                    "Order " + orderId + " is already " + order.getStatus()
                            + " and cannot be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orders.save(order);
        events.publish("order-cancelled", orderId);
        log.info("Order cancelled orderId={}", orderId);
    }

    /** The kitchen board: everything not yet served, oldest ticket first. */
    @Transactional(readOnly = true)
    public List<FoodOrder> activeTickets() {
        return orders.findByStatusNotInOrderByPlacedAtAsc(
                List.of(OrderStatus.SERVED, OrderStatus.CANCELLED));
    }

    @Transactional(readOnly = true)
    public List<FoodOrder> history() {
        return orders.findByStatusNotInOrderByPlacedAtAsc(List.of(OrderStatus.CANCELLED))
                .stream()
                .sorted(Comparator.comparing(FoodOrder::getPlacedAt).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public long cancelledOrderCount() {
        return orders.countByStatus(OrderStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public long cancelledCount() {
        return orders.countByStatus(OrderStatus.CANCELLED);
    }
}
