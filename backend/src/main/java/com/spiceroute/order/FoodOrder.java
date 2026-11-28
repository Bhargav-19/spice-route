package com.spiceroute.order;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A ticket. Named FoodOrder because "order" is a reserved word in SQL and the
 * table has to be quoted anyway -- the class name may as well say what it is.
 */
@Entity
@Table(name = "orders")
public class FoodOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private int tableNumber;

    @Enumerated(EnumType.STRING) // Store "COOKING", not the ordinal 1. Reordering the enum must not rewrite history.
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PLACED;

    @Column(nullable = false)
    private Instant placedAt = Instant.now();

    @Column(precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderLine> lines = new ArrayList<>();

    protected FoodOrder() {
        // Required by JPA.
    }

    public FoodOrder(String customerName, int tableNumber) {
        this.customerName = customerName;
        this.tableNumber = tableNumber;
        this.status = OrderStatus.PLACED;
        this.placedAt = Instant.now();
    }

    /** Keeps both sides of the relationship in step -- JPA will not do it for you. */
    public void addLine(OrderLine line) {
        line.setOrder(this);
        this.lines.add(line);
        recalculateTotal();
    }

    private void recalculateTotal() {
        this.total = lines.stream()
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    /** How many dishes in total -- handy for the "3 items" badge in the UI. */
    public int getItemCount() {
        return lines.stream().mapToInt(OrderLine::getQuantity).sum();
    }
}
