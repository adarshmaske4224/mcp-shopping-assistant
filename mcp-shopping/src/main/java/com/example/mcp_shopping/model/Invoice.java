package com.example.mcp_shopping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * INVOICE ENTITY — Maps to the "invoices" table.
 *
 * Represents a tax invoice generated for a completed order.
 *
 * WHY A SEPARATE ENTITY (not just fields on Order)?
 * - Single Responsibility: An Order represents "what was purchased."
 *   An Invoice represents "the financial document."
 * - Not every order needs an invoice immediately (generated on demand).
 * - Invoices have their own lifecycle: they can be voided, regenerated,
 *   sent via email, etc.
 * - Different tax rules might apply (GST, VAT, Sales Tax) — keeping
 *   this logic in its own entity keeps things clean.
 *
 * RELATIONSHIP: @OneToOne with Order
 * - Each Order has at most ONE Invoice
 * - Each Invoice belongs to exactly ONE Order
 * - We enforce this via @JoinColumn(unique = true)
 */
@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @OneToOne — exactly one invoice per order.
     * unique = true on the join column enforces this at the DB level.
     * If someone tries to create a second invoice for the same order,
     * PostgreSQL will reject it with a unique constraint violation.
     */
    @OneToOne
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    /**
     * Human-readable invoice number, e.g., "INV-2026-00042"
     * Format: INV-{year}-{zero-padded sequential number}
     * This is what appears on the printed/displayed invoice.
     */
    @Column(nullable = false, unique = true)
    private String invoiceNumber;

    @Column(nullable = false)
    private LocalDateTime generatedAt;

    /** Sum of all line items BEFORE tax */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /** Tax amount (we'll use 18% GST) */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tax;

    /** Final amount: subtotal + tax */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
}
