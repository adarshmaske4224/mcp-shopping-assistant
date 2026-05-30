package com.example.mcp_shopping.tool;

import com.example.mcp_shopping.model.Product;
import com.example.mcp_shopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * INVENTORY TOOL — MCP tool for checking product stock levels.
 *
 * This is intentionally simple — a focused, single-purpose tool.
 * Claude calls this when users ask about availability without
 * needing the full product search results.
 *
 * Examples of when Claude would choose THIS tool over searchProducts:
 * - "Is the MacBook in stock?" → checkInventory (focused query)
 * - "Show me laptops" → searchProducts (browsing/discovery)
 * - "How many AirPods are left?" → checkInventory
 * - "What electronics do you have?" → searchProducts
 *
 * Having separate tools helps Claude make better decisions because
 * each tool has a clear, specific purpose.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryTool {

    private final ProductRepository productRepository;

    @Tool(description = "Check the inventory/stock status of a specific product by its ID. " +
            "Returns the product name, current stock quantity, and availability status. " +
            "Use this when the user asks about availability or stock of a specific product.")
    public String checkInventory(
            @ToolParam(description = "The product ID to check inventory for") Long productId) {

        log.info("MCP Tool called: checkInventory(productId={})", productId);

        Optional<Product> productOpt = productRepository.findById(productId);

        if (productOpt.isEmpty()) {
            return "Error: Product with ID " + productId + " not found.";
        }

        Product product = productOpt.get();
        String status;

        // Determine stock status with helpful categories
        if (product.getStockQuantity() <= 0) {
            status = "OUT OF STOCK";
        } else if (product.getStockQuantity() <= 5) {
            status = "LOW STOCK - Order soon!";
        } else {
            status = "IN STOCK";
        }

        return String.format(
                "Product: %s (ID: %d)\n" +
                "Category: %s\n" +
                "Price: $%.2f\n" +
                "Stock Quantity: %d\n" +
                "Status: %s",
                product.getName(), product.getId(),
                product.getCategory(),
                product.getPrice(),
                product.getStockQuantity(),
                status
        );
    }
}
