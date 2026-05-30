package com.example.ai_gateway_shopping.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CHAT SERVICE — The orchestrator between the user, Claude, and MCP tools.
 *
 * WHAT THIS SERVICE DOES:
 * 1. Receives a user message + session ID
 * 2. Injects the session ID into the prompt (so Claude can use it for tool calls)
 * 3. Sends the message to Claude via the ChatClient
 * 4. Claude reads the message, decides if tools are needed, calls them via MCP
 * 5. Claude generates a final human-friendly response
 * 6. We return that response
 *
 * CONVERSATION HISTORY:
 * We DON'T manage conversation history manually here. Spring AI's ChatClient
 * handles multi-turn conversations when used with advisors. For simplicity
 * in this version, each request is independent. The system prompt + session ID
 * gives Claude enough context to work with cart/order state.
 *
 * WHY ConcurrentHashMap (for future use):
 * If we add conversation history later, ConcurrentHashMap is thread-safe
 * for concurrent access. Regular HashMap can corrupt data when two threads
 * read/write simultaneously.
 *
 * THE FLOW IN DETAIL:
 * When chatClient.prompt(message).call() happens:
 * 1. Spring AI sends the message + tool definitions to Claude API
 * 2. Claude analyzes and may respond with a TOOL_CALL
 *    (e.g., "call searchProducts with keyword='laptop'")
 * 3. Spring AI intercepts the TOOL_CALL, routes it via MCP to our server
 * 4. MCP Server executes the tool, returns the result
 * 5. Spring AI sends the tool result BACK to Claude
 * 6. Claude reads the result and generates a human-friendly response
 * 7. Steps 2-6 may repeat if Claude needs to call multiple tools
 * 8. Final text response is returned to us
 *
 * ALL of steps 2-7 happen AUTOMATICALLY inside the .call() method.
 * We don't write any tool-routing code — Spring AI + MCP handle it.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatClient chatClient;

    /**
     * Send a user message to Claude and get a response.
     *
     * @param sessionId — unique session identifier (used by MCP tools for cart/order ops)
     * @param userMessage — the user's natural language message
     * @return Claude's response text (may include results from tool calls)
     */
    public String chat(String sessionId, String userMessage) {
        log.info("Processing chat for session '{}': {}", sessionId, userMessage);

        try {
            /*
             * WHY WE INJECT sessionId INTO THE USER PROMPT:
             * Claude needs the sessionId to call tools like addToCart(sessionId, ...).
             * Instead of making the frontend pass it separately, we prepend it to
             * the user's message. Claude reads it and uses it automatically.
             *
             * Example of what Claude receives:
             * "[Session: abc-123] Show me laptops"
             *
             * Claude then calls: searchProducts(keyword="laptops", category="")
             * And for cart ops: addToCart(sessionId="abc-123", productId=1, quantity=1)
             */
            String enhancedMessage = String.format(
                    "[User Session ID: %s]\n\nUser message: %s",
                    sessionId, userMessage
            );

            String response = chatClient
                    .prompt(enhancedMessage)    // Send the enhanced message to Claude
                    .call()                     // Execute (this triggers tool calls if needed)
                    .content();                 // Extract the final text response

            log.info("Claude response for session '{}': {} chars", sessionId,
                    response != null ? response.length() : 0);

            return response;

        } catch (Exception e) {
            log.error("Error processing chat for session '{}': {}", sessionId, e.getMessage(), e);
            return "I'm sorry, I encountered an error processing your request. " +
                   "Please try again. Error: " + e.getMessage();
        }
    }
}
