package com.example.mcp_shopping.config;

import com.example.mcp_shopping.tool.*;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP SERVER CONFIGURATION — Registers our custom @Tool beans with Spring AI.
 *
 * WHY THIS IS NEEDED:
 * Spring Boot's MCP Server auto-configuration looks for 'ToolCallbackProvider' beans
 * in the context. By defining this bean and passing our 5 tool services, we tell
 * Spring AI to scan these classes for methods annotated with @Tool and expose them
 * over the MCP protocol to the AI clients.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider mcpTools(
            ProductSearchTool productSearchTool,
            CartTool cartTool,
            OrderTool orderTool,
            InventoryTool inventoryTool,
            InvoiceTool invoiceTool) {
            
        return MethodToolCallbackProvider.builder()
                .toolObjects(productSearchTool, cartTool, orderTool, inventoryTool, invoiceTool)
                .build();
    }
}
