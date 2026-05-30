package com.example.ai_gateway_shopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI GATEWAY — Entry point for the AI Shopping Gateway application.
 *
 * WHAT HAPPENS WHEN THIS STARTS:
 * 1. Spring Boot starts embedded Tomcat on port 8080
 * 2. OpenAI starter creates a ChatModel configured for Groq API
 * 3. MCP client connects to http://localhost:8081 (our MCP server) via SSE
 * 4. MCP client discovers all tools (searchProducts, addToCart, etc.)
 * 5. ChatClientConfig bean wires tools + Groq + system prompt together
 * 6. REST API becomes available at /api/chat
 * 7. Ready to receive messages from the React frontend!
 *
 * PREREQUISITES:
 * - MCP Shopping Server must be running on port 8081
 * - GROQ_API_KEY environment variable must be set
 *   (Get free key from https://console.groq.com)
 */
@SpringBootApplication
public class AiGatewayShoppingApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiGatewayShoppingApplication.class, args);
	}

}

