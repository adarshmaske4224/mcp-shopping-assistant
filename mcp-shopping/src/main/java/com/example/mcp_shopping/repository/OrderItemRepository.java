package com.example.mcp_shopping.repository;

import com.example.mcp_shopping.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * ORDER ITEM REPOSITORY — Data access layer for the "order_items" table.
 *
 * We don't need custom query methods here because OrderItems are always
 * accessed through their parent Order (via the @OneToMany relationship).
 * But having this repository lets us count items, run reports, etc.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // JpaRepository provides all CRUD methods we need.
    // OrderItems are typically accessed via Order.getItems(),
    // so we don't need custom queries here.
}
