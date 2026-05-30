package com.example.mcp_shopping.repository;

import com.example.mcp_shopping.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * INVOICE REPOSITORY — Data access layer for the "invoices" table.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    /**
     * Check if an invoice already exists for a given order.
     *
     * WHY THIS MATTERS (Idempotency):
     * If a user says "Generate invoice for order 42" twice, we should
     * return the SAME invoice, not create a duplicate. This method lets
     * us check first: "Does an invoice already exist for this order?"
     *
     * This is a key principle called IDEMPOTENCY — running the same
     * operation multiple times produces the same result.
     */
    Optional<Invoice> findByOrderId(Long orderId);
}
