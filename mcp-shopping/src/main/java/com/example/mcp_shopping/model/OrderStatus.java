package com.example.mcp_shopping.model;

/**
 * ORDER STATUS ENUM — Represents the lifecycle of an order.
 *
 * WHY AN ENUM (not a String)?
 * - Type safety: You can't accidentally set status to "Shippd" (typo).
 *   The compiler catches invalid values at build time.
 * - IDE support: Auto-complete shows all valid options.
 * - Refactoring: If you rename a status, the IDE updates all references.
 *
 * HOW JPA STORES THIS:
 * In the Order entity, we'll use @Enumerated(EnumType.STRING).
 * This stores the enum as a readable string in PostgreSQL:
 *   status = 'CONFIRMED' (not status = 1)
 * Using STRING instead of ORDINAL (integer) is critical because:
 *   - If you reorder enums, ordinal values change and corrupt existing data
 *   - Strings are human-readable when you query the DB directly
 *
 * ORDER LIFECYCLE:
 *   PENDING → CONFIRMED → SHIPPED → DELIVERED
 *                ↘ CANCELLED (can cancel before shipping)
 */
public enum OrderStatus {
    PENDING,      // Order just created, awaiting confirmation
    CONFIRMED,    // Payment confirmed, preparing to ship
    SHIPPED,      // Package is in transit
    DELIVERED,    // Customer received the package
    CANCELLED     // Order was cancelled
}
