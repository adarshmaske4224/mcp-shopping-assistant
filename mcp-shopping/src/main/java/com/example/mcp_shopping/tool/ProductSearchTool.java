package com.example.mcp_shopping.tool;

import com.example.mcp_shopping.model.Product;
import com.example.mcp_shopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PRODUCT SEARCH TOOL — Exposed to Claude via MCP.
 *
 * HOW MCP TOOL REGISTRATION WORKS:
 * 1. This class is annotated with @Service → Spring creates it as a bean
 * 2. The method is annotated with @Tool → Spring AI MCP Server scans for these
 * 3. Spring AI extracts the method name, description, and parameter descriptions
 * 4. It creates an MCP Tool Definition (JSON schema) like:
 *    {
 *      "name": "searchProducts",
 *      "description": "Search for products...",
 *      "inputSchema": {
 *        "type": "object",
 *        "properties": {
 *          "keyword": { "type": "string", "description": "..." },
 *          "category": { "type": "string", "description": "..." }
 *        }
 *      }
 *    }
 * 5. When an MCP client connects, it discovers this tool definition
 * 6. Claude reads the description to decide WHEN to call this tool
 * 7. When Claude calls it, Spring AI deserializes the params and invokes this method
 *
 * WHY TOOL DESCRIPTIONS MATTER:
 * Claude decides which tool to use based ENTIRELY on the description text.
 * A vague description like "search stuff" → Claude calls it at wrong times.
 * A precise description like below → Claude knows exactly when to use it.
 *
 * @RequiredArgsConstructor (Lombok) — generates a constructor that accepts
 * all final fields. Since productRepository is final, Lombok creates:
 * public ProductSearchTool(ProductRepository productRepository) { ... }
 * Spring uses this constructor for dependency injection.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductSearchTool {

    private final ProductRepository productRepository;

    /**
     * MCP TOOL: Search for products by keyword and/or category.
     *
     * Claude will call this when the user says things like:
     * - "Show me laptops"
     * - "Do you have any headphones?"
     * - "What electronics do you sell?"
     * - "Find me a yoga mat"
     *
     * @param keyword — search term to match against product names (can be empty/null)
     * @param category — category filter (can be empty/null)
     * @return formatted string of matching products (Claude reads this and paraphrases)
     */
    @Tool(description = "Search for products in the store by keyword and/or category. " +
            "Returns a list of matching products with their ID, name, price, description, " +
            "category, and stock quantity. Use this when the user wants to browse, find, " +
            "or look for products. If no keyword or category provided, returns all products.")
    public String searchProducts(
            @ToolParam(description = "Search keyword to match against product names. " +
                    "Pass empty string to skip keyword filtering.") String keyword,
            @ToolParam(description = "Category filter. Valid values: Electronics, Clothing, " +
                    "Home, Books, Sports. Pass empty string for all categories.") String category) {

        log.info("MCP Tool called: searchProducts(keyword='{}', category='{}')", keyword, category);

        List<Product> results;

        // Determine which query to use based on what filters are provided
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasKeyword && hasCategory) {
            // Both filters: find products in this category matching the keyword
            results = productRepository.findByCategoryAndNameContainingIgnoreCase(category, keyword);
        } else if (hasCategory) {
            // Category only: all products in this category
            results = productRepository.findByCategory(category);
        } else if (hasKeyword) {
            // Keyword only: search across all categories
            results = productRepository.findByNameContainingIgnoreCase(keyword);
        } else {
            // No filters: return everything
            results = productRepository.findAll();
        }

        if (results.isEmpty()) {
            return "No products found matching your search criteria.";
        }

        // Format results as a readable text table for Claude
        // We use StringBuilder because string concatenation in loops creates
        // many temporary objects (performance issue). StringBuilder mutates in-place.
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Found %d product(s):\n\n", results.size()));

        for (Product p : results) {
            sb.append(String.format(
                    "ID: %d | Name: %s | Price: $%.2f | Category: %s | In Stock: %d\n" +
                    "  Description: %s\n\n",
                    p.getId(), p.getName(), p.getPrice(), p.getCategory(),
                    p.getStockQuantity(), p.getDescription()
            ));
        }

        return sb.toString();
    }
}
