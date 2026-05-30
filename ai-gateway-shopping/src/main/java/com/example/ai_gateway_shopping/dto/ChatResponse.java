package com.example.ai_gateway_shopping.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CHAT RESPONSE DTO — Data Transfer Object for outgoing chat responses.
 *
 * This is what the frontend receives after sending a ChatRequest.
 * Spring automatically converts this to JSON:
 *
 * ChatResponse object → JSON:
 * {
 *   "sessionId": "abc-123-def",
 *   "response": "Here are the laptops we have...",
 *   "timestamp": "2026-05-25T17:30:00"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /** Same session ID echoed back so the frontend can correlate */
    private String sessionId;

    /** Claude's response text — this is what gets displayed in the chat UI */
    private String response;

    /** ISO-8601 timestamp of when the response was generated */
    private String timestamp;
}
