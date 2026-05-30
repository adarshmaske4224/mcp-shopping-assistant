package com.example.mcp_shopping.tool;

import com.example.mcp_shopping.model.Invoice;
import com.example.mcp_shopping.model.Order;
import com.example.mcp_shopping.model.OrderItem;
import com.example.mcp_shopping.repository.InvoiceRepository;
import com.example.mcp_shopping.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * INVOICE TOOL — MCP tool for generating invoices for completed orders.
 *
 * KEY DESIGN DECISIONS:
 *
 * 1. IDEMPOTENCY: If an invoice already exists for this order, we return
 *    the existing one instead of creating a duplicate. This is critical
 *    because Claude might call this tool multiple times if the user asks
 *    "show my invoice" after "generate an invoice."
 *
 * 2. TAX CALCULATION: We apply 18% GST (Goods and Services Tax).
 *    In a real app, tax rates would vary by location, product type, etc.
 *    We use BigDecimal.multiply() for exact decimal math.
 *
 * 3. INVOICE NUMBER FORMAT: "INV-2026-00042"
 *    - INV = prefix to identify it's an invoice
 *    - 2026 = year (for chronological organization)
 *    - 00042 = zero-padded ID (for consistent formatting)
 *
 * 4. FORMATTED OUTPUT: We return a nicely formatted text invoice that
 *    Claude can include directly in its response. Claude typically adds
 *    context like "Here's your invoice:" before the formatted text.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceTool {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;

    /** Tax rate: 18% GST */
    private static final BigDecimal TAX_RATE = new BigDecimal("0.18");

    @Tool(description = "Generate a tax invoice for a completed order. " +
            "Requires the order ID. The invoice includes item details, subtotal, " +
            "tax (18% GST), and total amount. If an invoice already exists for " +
            "the order, returns the existing invoice.")
    @Transactional
    public String generateInvoice(
            @ToolParam(description = "The order ID to generate an invoice for") Long orderId) {

        log.info("MCP Tool called: generateInvoice(orderId={})", orderId);

        // Step 1: Verify the order exists
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) {
            return "Error: Order with ID " + orderId + " not found.";
        }

        Order order = orderOpt.get();

        // Step 2: Check for existing invoice (idempotency)
        // If user asks "generate invoice" twice, return the same one
        Optional<Invoice> existingInvoice = invoiceRepository.findByOrderId(orderId);
        if (existingInvoice.isPresent()) {
            log.info("Invoice already exists for order {}, returning existing", orderId);
            return formatInvoice(existingInvoice.get(), order);
        }

        // Step 3: Calculate tax
        BigDecimal subtotal = order.getTotalAmount();
        // multiply() returns exact result; setScale() rounds to 2 decimal places
        // RoundingMode.HALF_UP = standard rounding (0.005 → 0.01)
        BigDecimal tax = subtotal.multiply(TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalWithTax = subtotal.add(tax);

        // Step 4: Generate invoice number
        // We use the invoice's DB ID, but since we haven't saved yet,
        // we use the order ID + timestamp for uniqueness
        String invoiceNumber = String.format("INV-%d-%05d",
                LocalDateTime.now().getYear(), orderId);

        // Step 5: Create and save the invoice
        Invoice invoice = new Invoice();
        invoice.setOrder(order);
        invoice.setInvoiceNumber(invoiceNumber);
        invoice.setGeneratedAt(LocalDateTime.now());
        invoice.setSubtotal(subtotal);
        invoice.setTax(tax);
        invoice.setTotalAmount(totalWithTax);

        invoiceRepository.save(invoice);
        log.info("Generated invoice {} for order {}", invoiceNumber, orderId);

        return formatInvoice(invoice, order);
    }

    /**
     * Formats the invoice as a human-readable text document.
     * Claude will include this in its response to the user.
     *
     * We use box-drawing characters (─, │, ┌, ┐, └, ┘) for a nice
     * ASCII art border that looks great in both terminal and chat UI.
     */
    private String formatInvoice(Invoice invoice, Order order) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("┌──────────────────────────────────────────────────┐\n");
        sb.append("│                   TAX INVOICE                    │\n");
        sb.append("├──────────────────────────────────────────────────┤\n");
        sb.append(String.format("│  Invoice #: %-36s│\n", invoice.getInvoiceNumber()));
        sb.append(String.format("│  Date:      %-36s│\n", invoice.getGeneratedAt().format(formatter)));
        sb.append(String.format("│  Order #:   %-36s│\n", order.getId()));
        sb.append("├──────────────────────────────────────────────────┤\n");
        sb.append("│  Items:                                          │\n");

        for (OrderItem item : order.getItems()) {
            BigDecimal lineTotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            String itemLine = String.format("  %dx %s @ $%.2f = $%.2f",
                    item.getQuantity(), item.getProductName(),
                    item.getUnitPrice(), lineTotal);
            sb.append(String.format("│  %-48s│\n", itemLine));
        }

        sb.append("├──────────────────────────────────────────────────┤\n");
        sb.append(String.format("│  Subtotal:        %30s│\n",
                String.format("$%.2f", invoice.getSubtotal())));
        sb.append(String.format("│  Tax (18%% GST):   %30s│\n",
                String.format("$%.2f", invoice.getTax())));
        sb.append(String.format("│  TOTAL:           %30s│\n",
                String.format("$%.2f", invoice.getTotalAmount())));
        sb.append("├──────────────────────────────────────────────────┤\n");
        sb.append(String.format("│  Ship To: %-38s│\n",
                order.getShippingAddress() != null ? order.getShippingAddress() : "N/A"));
        sb.append("└──────────────────────────────────────────────────┘\n");

        return sb.toString();
    }
}
