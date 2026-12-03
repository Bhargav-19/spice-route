package com.spiceroute.order;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FoodOrderTest {

    @Test
    void lineItemsMaintainTotalsAndItemCount() {
        FoodOrder order = new FoodOrder("Customer", 4);
        OrderLine biryani = new OrderLine(1L, "Biryani", "🍛",
                new BigDecimal("340.00"), 2);
        OrderLine naan = new OrderLine(2L, "Naan", "🫓",
                new BigDecimal("70.00"), 1);

        order.addLine(biryani);
        order.addLine(naan);

        assertEquals("Customer", order.getCustomerName());
        assertEquals(4, order.getTableNumber());
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertNotNull(order.getPlacedAt());
        assertEquals(new BigDecimal("750.00"), order.getTotal());
        assertEquals(3, order.getItemCount());
        assertEquals(2, order.getLines().size());

        order.setStatus(OrderStatus.READY);
        assertEquals(OrderStatus.READY, order.getStatus());
    }

    @Test
    void orderLineCalculatesLineTotalAndExposesSnapshotFields() {
        OrderLine line = new OrderLine(8L, "Naan", "🫓",
                new BigDecimal("70.00"), 3);
        FoodOrder order = new FoodOrder("Customer", 1);

        order.addLine(line);

        assertEquals(8L, line.getMenuItemId());
        assertEquals("Naan", line.getName());
        assertEquals("🫓", line.getEmoji());
        assertEquals(new BigDecimal("70.00"), line.getUnitPrice());
        assertEquals(3, line.getQuantity());
        assertEquals(new BigDecimal("210.00"), line.getLineTotal());
        assertEquals(line, order.getLines().get(0));
    }
}
