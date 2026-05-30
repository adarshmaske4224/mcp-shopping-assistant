package com.example.mcp_shopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP SHOPPING SERVER — Entry point for the MCP Server application.
 *
 * @SpringBootApplication is a convenience annotation that combines:
 * - @Configuration: This class can define @Bean methods
 * - @EnableAutoConfiguration: Spring auto-configures based on dependencies
 *   (e.g., sees spring-ai-starter-mcp-server-webmvc → configures MCP server)
 * - @ComponentScan: Scans com.example.mcp_shopping and all sub-packages
 *   for @Service, @Repository, @Component, @Controller annotations
 *
 * WHAT HAPPENS WHEN THIS STARTS:
 * 1. Spring Boot starts the embedded Tomcat server on port 8081
 * 2. JPA connects to PostgreSQL and creates/updates tables
 * 3. Spring AI scans for @Tool methods and registers them as MCP tools
 * 4. DataSeeder runs and populates products (if empty)
 * 5. MCP SSE endpoint becomes available for clients to connect
 */
@SpringBootApplication
public class McpShoppingApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpShoppingApplication.class, args);
	}

}
