package com.example.mcp_shopping.tool;

import com.example.mcp_shopping.model.CartItem;
import com.example.mcp_shopping.model.Product;
import com.example.mcp_shopping.repository.CartItemRepository;
import com.example.mcp_shopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * CART TOOL — Three MCP tools for cart operations: add, remove, view.
 *
 * WHY THREE TOOLS IN ONE CLASS:
 * These tools share the same dependencies (CartItemRepository, ProductRepository)
 * and are logically related. Grouping them keeps the code organized.
 * Each @Tool method is registered as a SEPARATE MCP tool — Claude sees them
 * as three independent functions it can call.
 *
 * @Transactional EXPLAINED:
 * When addToCart runs, it does multiple DB operations:
 *   1. READ: check if product exists
 *   2. READ: check stock quantity
 *   3. READ: check if item already in cart
 *   4. WRITE: insert or update cart item
 *
 * Without @Transactional, another request could modify the data between
 * steps 2 and 4 (a race condition). For example:
 *   - Thread A: checks stock = 1, about to add to cart
 *   - Thread B: also checks stock = 1, adds to cart (now stock is "promised" to 2 users)
 *   - Thread A: adds to cart → we've over-promised!
 *
 * @Transactional wraps all steps in a single database transaction:
 *   - All operations see a consistent snapshot of the data
 *   - If any step fails, ALL changes are rolled back
 *   - Other transactions wait until this one commits
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CartTool {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    /**
     * MCP TOOL: Add a product to the user's shopping cart.
     *
     * Claude calls this when the user says:
     * - "Add the MacBook to my cart"
     * - "I want 2 AirPods"
     * - "Put the yoga mat in my basket"
     *
     * UPSERT LOGIC:
     * If the product is already in the cart, we INCREMENT the quantity
     * instead of creating a duplicate entry. This is called an "upsert"
     * (update if exists, insert if not).
     */
    @Tool(description = "Add a product to the shopping cart. Requires the session ID, " +
            "product ID, and quantity. Checks if the product is in stock before adding. " +
            "If the product is already in the cart, the quantity is increased.")
    @Transactional
    public String addToCart(
            @ToolParam(description = "The session ID of the user") String sessionId,
            @ToolParam(description = "The product ID to add to cart") Long productId,
            @ToolParam(description = "The quantity to add") Integer quantity) {

        log.info("MCP Tool called: addToCart(session='{}', productId={}, qty={})",
                sessionId, productId, quantity);

        // Step 1: Validate the product exists
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            return "Error: Product with ID " + productId + " not found.";
        }

        Product product = productOpt.get();

        // Step 2: Check stock availability
        if (product.getStockQuantity() < quantity) {
            return String.format("Error: Insufficient stock for '%s'. " +
                            "Requested: %d, Available: %d.",
                    product.getName(), quantity, product.getStockQuantity());
        }

        // Step 3: Check if product is already in cart (upsert logic)
        Optional<CartItem> existingItem =
                cartItemRepository.findBySessionIdAndProductId(sessionId, productId);

        if (existingItem.isPresent()) {
            // Product already in cart → increment quantity
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;

            // Validate total quantity against stock
            if (product.getStockQuantity() < newQuantity) {
                return String.format("Error: Cannot add %d more '%s'. " +
                                "Already %d in cart, only %d in stock.",
                        quantity, product.getName(),
                        item.getQuantity(), product.getStockQuantity());
            }

            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
            return String.format("Updated cart: '%s' quantity changed to %d. " +
                            "Unit price: $%.2f.",
                    product.getName(), newQuantity, product.getPrice());
        } else {
            // New item → create CartItem
            CartItem newItem = new CartItem();
            newItem.setSessionId(sessionId);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
            return String.format("Added to cart: %d x '%s' @ $%.2f each.",
                    quantity, product.getName(), product.getPrice());
        }
    }

    /**
     * MCP TOOL: Remove a product from the shopping cart.
     *
     * Claude calls this when the user says:
     * - "Remove the MacBook from my cart"
     * - "Take the headphones out"
     * - "I don't want the yoga mat anymore"
     */
    @Tool(description = "Remove a product from the shopping cart. Requires the session ID " +
            "and product ID. Removes the entire cart item regardless of quantity.")
    @Transactional
    public String removeFromCart(
            @ToolParam(description = "The session ID of the user") String sessionId,
            @ToolParam(description = "The product ID to remove from cart") Long productId) {

        log.info("MCP Tool called: removeFromCart(session='{}', productId={})",
                sessionId, productId);

        Optional<CartItem> cartItem =
                cartItemRepository.findBySessionIdAndProductId(sessionId, productId);

        if (cartItem.isEmpty()) {
            return "Error: Product with ID " + productId + " is not in your cart.";
        }

        String productName = cartItem.get().getProduct().getName();
        cartItemRepository.delete(cartItem.get());
        return String.format("Removed '%s' from your cart.", productName);
    }

    /**
     * MCP TOOL: View all items in the shopping cart with totals.
     *
     * Claude calls this when the user says:
     * - "What's in my cart?"
     * - "Show me my cart"
     * - "How much is my total?"
     */
    @Tool(description = "View all items in the shopping cart for a session. " +
            "Shows product names, quantities, unit prices, line totals, and grand total.")
    public String viewCart(
            @ToolParam(description = "The session ID of the user") String sessionId) {

        log.info("MCP Tool called: viewCart(session='{}')", sessionId);

        List<CartItem> items = cartItemRepository.findBySessionId(sessionId);

        if (items.isEmpty()) {
            return "Your cart is empty.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Shopping Cart:\n");
        sb.append("─".repeat(60)).append("\n");

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (CartItem item : items) {
            Product p = item.getProduct();
            // Calculate line total: quantity × unit price
            BigDecimal lineTotal = p.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            grandTotal = grandTotal.add(lineTotal);

            sb.append(String.format(
                    "  %d x %s (ID: %d) @ $%.2f = $%.2f\n",
                    item.getQuantity(), p.getName(), p.getId(),
                    p.getPrice(), lineTotal
            ));
        }

        sb.append("─".repeat(60)).append("\n");
        sb.append(String.format("  TOTAL: $%.2f  (%d item(s))\n",
                grandTotal, items.size()));

        return sb.toString();
    }
}
