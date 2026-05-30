package com.example.mcp_shopping.repository;

import com.example.mcp_shopping.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CART ITEM REPOSITORY — Data access layer for the "cart_items" table.
 *
 * Key operations:
 * - Get all items in a user's cart (by sessionId)
 * - Check if a specific product is already in the cart
 * - Clear the cart after order placement
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * Get all cart items for a specific session.
     * Used by viewCart() to show cart contents.
     */
    List<CartItem> findBySessionId(String sessionId);

    /**
     * Check if a product is already in the user's cart.
     * Returns Optional.empty() if not found.
     *
     * WHY Optional<CartItem> instead of CartItem?
     * - If the product isn't in the cart, returning null is error-prone
     *   (NullPointerException if you forget to check).
     * - Optional forces you to handle the "not found" case explicitly:
     *   cartRepo.findBySessionIdAndProductId("s1", 5L)
     *           .ifPresent(item -> item.setQuantity(item.getQuantity() + 1));
     */
    Optional<CartItem> findBySessionIdAndProductId(String sessionId, Long productId);

    /**
     * Delete all cart items for a session. Called after placing an order
     * to clear the cart. Spring Data generates:
     * DELETE FROM cart_items WHERE session_id = ?
     */
    void deleteBySessionId(String sessionId);
}
