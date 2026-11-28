package com.spiceroute.order;

/**
 * The life of a ticket, from the customer tapping "Place order" to the plate
 * landing on the table. The kitchen dashboard moves tickets left to right.
 */
public enum OrderStatus {
    PLACED,
    COOKING,
    READY,
    SERVED,
    CANCELLED
}
