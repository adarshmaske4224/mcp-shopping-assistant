package com.example.mcp_shopping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * ORDER ITEM ENTITY — Maps to the "order_items" table.
 *
 * Represents a single line item within an order.
 * Example: "2x MacBook Pro @ $1,299.00 each"
 *
 * WHY WE COPY PRODUCT DATA (not just reference the Product):
 * Imagine this scenario:
 *   1. User orders a laptop at $999
 *   2. Next month, you change the laptop price to $1,099
 *   3. The user checks their old order — it should still show $999!
 *
 * If we just stored a reference to the Product, the order would show
 * the NEW price ($1,099), which is wrong. So we COPY the product name
 * and price at the time of ordering. This is called "snapshotting" and
 * it's standard practice in every e-commerce system.
 *
 * RELATIONSHIP: @ManyToOne with Order
 * - Many OrderItems belong to ONE Order
 * - @JoinColumn creates the "order_id" foreign key column
 * - @JsonIgnore prevents infinite recursion when serializing to JSON
 *   (Order has items → each item has order → that order has items → ...)
 */
@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The parent Order this item belongs to.
     * @ManyToOne = many items can belong to one order.
     * @JoinColumn = creates "order_id" column as foreign key.
     */
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * SNAPSHOT FIELDS — copied from Product at order time.
     * These values are frozen and won't change even if the product
     * is updated or deleted later.
     */
    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
}
