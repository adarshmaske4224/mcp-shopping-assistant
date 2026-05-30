package com.example.mcp_shopping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ORDER ENTITY — Maps to the "orders" table.
 *
 * Represents a completed purchase. Once a user checks out their cart,
 * we create an Order with OrderItems (copies of what was in the cart).
 *
 * WHY "orders" NOT "order":
 * "ORDER" is a reserved keyword in SQL (ORDER BY). Using it as a table
 * name causes syntax errors. We use "orders" (plural) to avoid this.
 *
 * WHY SEPARATE FROM CART:
 * - Cart is MUTABLE: add/remove items freely
 * - Order is IMMUTABLE: a historical record of what was purchased
 * - Cart gets cleared after checkout; orders persist forever
 * - This is standard e-commerce design (Amazon, Shopify, etc.)
 *
 * RELATIONSHIP: @OneToMany with OrderItem
 * - One Order has MANY OrderItems (line items)
 * - cascade = ALL: when we save an Order, its OrderItems are saved too
 * - orphanRemoval = true: if an OrderItem is removed from the list,
 *   it gets deleted from the DB automatically
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sessionId;

    /**
     * @OneToMany — One order has many line items.
     * mappedBy = "order" — the OrderItem entity owns the relationship
     * (it has the @ManyToOne and the foreign key column).
     *
     * cascade = CascadeType.ALL — means:
     *   - When we save the Order, all its OrderItems are saved too (PERSIST)
     *   - When we delete the Order, all its OrderItems are deleted too (REMOVE)
     *   This lets us do: order.getItems().add(item); orderRepo.save(order);
     *   and JPA handles saving the items automatically.
     *
     * orphanRemoval = true — if you do order.getItems().remove(item),
     * JPA will DELETE that item from the database, not just unlink it.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    /**
     * @Enumerated(EnumType.STRING) — stores the enum as a string in the DB.
     * The "status" column will contain values like 'CONFIRMED', 'SHIPPED', etc.
     * NEVER use EnumType.ORDINAL (stores as integer) — it breaks if you
     * reorder or insert new enum values.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    /**
     * When the order was created. We set this in the tool method,
     * not auto-generated, so we have full control.
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(length = 500)
    private String shippingAddress;
}
