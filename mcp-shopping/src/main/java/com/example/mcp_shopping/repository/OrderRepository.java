package com.example.mcp_shopping.repository;

import com.example.mcp_shopping.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ORDER REPOSITORY — Data access layer for the "orders" table.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Get all orders for a session, sorted by newest first.
     * "OrderByCreatedAtDesc" in the method name means:
     * ORDER BY created_at DESC
     *
     * Used when the user asks "Show me my orders" or when we need
     * to find the latest order for invoice generation.
     */
    List<Order> findBySessionIdOrderByCreatedAtDesc(String sessionId);
}
