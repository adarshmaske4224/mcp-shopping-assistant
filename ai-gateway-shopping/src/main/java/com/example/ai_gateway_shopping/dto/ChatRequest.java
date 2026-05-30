package com.example.ai_gateway_shopping.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CHAT REQUEST DTO — Data Transfer Object for incoming chat messages.
 *
 * WHAT IS A DTO?
 * A DTO is a simple container class used to transfer data between layers.
 * It's NOT an entity (no @Entity, no database mapping). It's just a Java
 * object that maps to JSON:
 *
 * JSON (from React):
 * {
 *   "sessionId": "abc-123-def",
 *   "message": "Show me laptops under $1500"
 * }
 *
 * Gets auto-mapped by Spring to → ChatRequest(sessionId="abc-123-def",
 *                                              message="Show me laptops under $1500")
 *
 * HOW THE MAPPING WORKS:
 * When the controller has @RequestBody ChatRequest request, Spring:
 * 1. Reads the JSON from the HTTP request body
 * 2. Uses Jackson (JSON library) to deserialize it
 * 3. Creates a ChatRequest instance with matching field names
 * This is why field names must match the JSON keys.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    /**
     * Unique session identifier for this user/browser tab.
     * The React frontend generates a UUID on page load and sends it
     * with every request. This lets us:
     * - Maintain separate conversation histories per user
     * - Link cart items and orders to the right user
     */
    private String sessionId;

    /**
     * The user's message to the AI assistant.
     * Examples: "Show me laptops", "Add AirPods to my cart", "Place my order"
     */
    private String message;
}
