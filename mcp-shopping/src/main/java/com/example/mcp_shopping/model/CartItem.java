package com.example.mcp_shopping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CART ITEM ENTITY — Maps to the "cart_items" table.
 *
 * Represents a single item in a user's shopping cart.
 *
 * WHY sessionId INSTEAD OF userId:
 * Since we don't have authentication yet, we use a sessionId to identify
 * whose cart this is. The frontend generates a UUID when the user opens
 * the app, and sends it with every request. This way:
 * - Each browser tab gets its own cart
 * - No login required
 * - Easy to upgrade to userId later when auth is added
 *
 * RELATIONSHIP: @ManyToOne with Product
 * - Many CartItems can reference the SAME Product
 *   (e.g., 5 different users all have "MacBook" in their cart)
 * - JPA creates a "product_id" foreign key column in cart_items table
 * - @JoinColumn names that foreign key column explicitly
 */
@Entity
@Table(name = "cart_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Session identifier — links this cart item to a specific user session.
     * Not a foreign key — it's just a string that the frontend generates.
     */
    @Column(nullable = false)
    private String sessionId;

    /**
     * @ManyToOne — the most common JPA relationship. It means:
     * "Many cart items can point to ONE product"
     *
     * @JoinColumn(name = "product_id") — tells JPA to create a column
     * called "product_id" in the cart_items table that holds the foreign key
     * to the products table.
     *
     * When you load a CartItem, JPA automatically loads the associated
     * Product object too (eager fetch by default for @ManyToOne).
     */
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * How many of this product the user wants.
     * Validated against stockQuantity when adding to cart and at checkout.
     */
    @Column(nullable = false)
    private Integer quantity;
}
