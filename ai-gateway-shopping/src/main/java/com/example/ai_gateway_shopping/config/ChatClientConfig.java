package com.example.ai_gateway_shopping.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * CHAT CLIENT CONFIGURATION — Wires Claude + MCP tools together.
 *
 * THIS IS WHERE THE MAGIC HAPPENS:
 * This single @Bean method connects three things:
 * 1. Claude (via the Anthropic starter's auto-configured ChatModel)
 * 2. MCP tools (via the MCP client starter's auto-configured ToolCallbackProvider)
 * 3. A system prompt (that tells Claude how to behave)
 *
 * HOW DEPENDENCY INJECTION WORKS HERE:
 * - ChatClient.Builder: Auto-configured by spring-ai-anthropic-spring-boot-starter.
 *   It knows how to talk to Claude's API (auth, endpoints, serialization).
 * - ToolCallbackProvider: Auto-configured by spring-ai-starter-mcp-client.
 *   When the app starts, the MCP client connects to http://localhost:8081,
 *   discovers all @Tool methods, and wraps them as ToolCallbacks.
 *
 * Spring sees this @Bean method, resolves both parameters from the
 * application context, and calls this method to create the ChatClient.
 *
 * THE SYSTEM PROMPT:
 * The system prompt is prepended to EVERY conversation with Claude.
 * It shapes Claude's personality, defines its role, and sets boundaries.
 * Think of it as the "job description" for the AI assistant.
 * Claude will follow these instructions while also using the MCP tools
 * to fulfill user requests.
 */
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder,
                                 ToolCallbackProvider mcpTools) {
        return builder
                .defaultSystem("""
                    You are ShopBot, a friendly and knowledgeable AI shopping assistant.
                    
                    YOUR CAPABILITIES:
                    - Search for products by name, keyword, or category
                    - Add products to the user's shopping cart
                    - Remove products from the user's cart
                    - Show cart contents and totals
                    - Place orders with shipping addresses
                    - Check product inventory/stock levels
                    - Generate tax invoices for completed orders
                    
                    GUIDELINES:
                    - Always be conversational, helpful, and enthusiastic about products.
                    - When showing products, format them nicely and mention prices.
                    - When a user wants to add something to cart, use the product ID from search results.
                    - Always confirm actions (e.g., "Added MacBook Pro to your cart!").
                    - If a product is out of stock, suggest alternatives.
                    - The user's session ID will be provided in the conversation context.
                      Use this session ID for all cart and order operations.
                    - For currency, use USD ($).
                    - When the user asks to place an order, ask for a shipping address if not provided.
                    - After placing an order, offer to generate an invoice.
                    """)
                .defaultToolCallbacks(mcpTools)
                .build();
    }
}
