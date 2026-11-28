package com.spiceroute.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A single line on the ticket: "2 x Chicken Biryani at 320.00".
 *
 * The name and unit price are copied in at order time rather than read back
 * through the menu. If the kitchen reprices biryani tomorrow, yesterday's bill
 * must not change.
 */
@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonIgnore // Without this, serialising an order recurses order -> line -> order.
    private FoodOrder order;

    private Long menuItemId;

    private String name;

    private String emoji;

    private BigDecimal unitPrice;

    private int quantity;

    protected OrderLine() {
        // Required by JPA.
    }

    public OrderLine(Long menuItemId, String name, String emoji, BigDecimal unitPrice, int quantity) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.emoji = emoji;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    /** Not persisted -- computed on the way out so the UI never does money maths. */
    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public String getEmoji() {
        return emoji;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    void setOrder(FoodOrder order) {
        this.order = order;
    }
}
