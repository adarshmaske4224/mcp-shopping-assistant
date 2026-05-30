package com.example.mcp_shopping.tool;

import com.example.mcp_shopping.model.*;
import com.example.mcp_shopping.repository.CartItemRepository;
import com.example.mcp_shopping.repository.OrderRepository;
import com.example.mcp_shopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ORDER TOOL — MCP tool for placing orders.
 *
 * THE ORDER PLACEMENT FLOW (what happens step by step):
 * 1. Fetch all cart items for this session
 * 2. Validate cart is not empty
 * 3. For each cart item:
 *    a. Re-check stock (it could have changed since adding to cart)
 *    b. Create an OrderItem (copy/snapshot product data)
 *    c. Decrement the product's stock quantity
 * 4. Calculate total amount
 * 5. Create and save the Order entity
 * 6. Clear the cart (delete all cart items for this session)
 * 7. Return confirmation with order details
 *
 * WHY RE-CHECK STOCK AT CHECKOUT:
 * Imagine: User adds 5 laptops to cart → goes to lunch → comes back → checks out.
 * In that time, someone else might have bought 4 laptops. If we don't re-check,
 * we'd try to sell 5 when only 1 is left. This is called "optimistic inventory"
 * and it's how every major e-commerce platform works.
 *
 * WHY THE WHOLE METHOD IS @Transactional:
 * If step 3c (decrement stock) succeeds but step 5 (save order) fails,
 * we'd have decremented stock without creating an order — lost inventory!
 * @Transactional ensures: if ANY step fails, ALL changes roll back.
 * The database goes back to exactly how it was before the method started.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderTool {

    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Tool(description = "Place an order from the current shopping cart contents. " +
            "Converts all cart items into an order, decrements stock, and clears the cart. " +
            "Requires session ID and shipping address. Returns order confirmation with order ID.")
    @Transactional
    public String placeOrder(
            @ToolParam(description = "The session ID of the user") String sessionId,
            @ToolParam(description = "The shipping address for delivery") String shippingAddress) {

        log.info("MCP Tool called: placeOrder(session='{}', address='{}')",
                sessionId, shippingAddress);

        // Step 1: Get all cart items
        List<CartItem> cartItems = cartItemRepository.findBySessionId(sessionId);

        // Step 2: Validate cart is not empty
        if (cartItems.isEmpty()) {
            return "Error: Your cart is empty. Add some items before placing an order.";
        }

        // Step 3: Create the Order entity
        Order order = new Order();
        order.setSessionId(sessionId);
        order.setShippingAddress(shippingAddress);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Step 4: Process each cart item
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            // Re-check stock (might have changed since added to cart)
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                return String.format(
                        "Error: Insufficient stock for '%s'. " +
                        "You want %d but only %d are available. " +
                        "Please update your cart and try again.",
                        product.getName(),
                        cartItem.getQuantity(),
                        product.getStockQuantity());
            }

            // Create OrderItem (SNAPSHOT the current product data)
            // We copy name and price so they're frozen in time
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);                         // link to parent order
            orderItem.setProductName(product.getName());       // snapshot name
            orderItem.setUnitPrice(product.getPrice());        // snapshot price
            orderItem.setQuantity(cartItem.getQuantity());     // from cart
            order.getItems().add(orderItem);

            // Calculate line total and add to running total
            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);

            // Decrement stock
            product.setStockQuantity(
                    product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);

        // Step 5: Save the order (cascade saves all OrderItems too)
        Order savedOrder = orderRepository.save(order);

        // Step 6: Clear the cart
        cartItemRepository.deleteBySessionId(sessionId);

        // Step 7: Return confirmation
        StringBuilder sb = new StringBuilder();
        sb.append("✅ Order placed successfully!\n\n");
        sb.append(String.format("Order ID: %d\n", savedOrder.getId()));
        sb.append(String.format("Status: %s\n", savedOrder.getStatus()));
        sb.append(String.format("Shipping to: %s\n", shippingAddress));
        sb.append(String.format("Items ordered: %d\n", savedOrder.getItems().size()));
        sb.append(String.format("Total: $%.2f\n", totalAmount));
        sb.append("\nItems:\n");
        for (OrderItem item : savedOrder.getItems()) {
            sb.append(String.format("  - %d x %s @ $%.2f\n",
                    item.getQuantity(), item.getProductName(), item.getUnitPrice()));
        }

        return sb.toString();
    }
}
