package com.example.ai_gateway_shopping.controller;

import com.example.ai_gateway_shopping.dto.ChatRequest;
import com.example.ai_gateway_shopping.dto.ChatResponse;
import com.example.ai_gateway_shopping.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * CHAT CONTROLLER — REST API endpoints for the shopping assistant.
 *
 * @RestController vs @Controller:
 * - @Controller: Returns view names (HTML templates). Used with Thymeleaf, JSP, etc.
 * - @RestController: Returns data directly as JSON. Equivalent to @Controller + @ResponseBody
 *   on every method. This is what we want for an API.
 *
 * @RequestMapping("/api/chat"):
 * Sets the base path for all endpoints in this controller.
 * So @PostMapping becomes POST /api/chat
 * And @DeleteMapping("/history/{id}") becomes DELETE /api/chat/history/{id}
 *
 * REQUEST FLOW:
 * 1. React sends: POST /api/chat { sessionId: "abc", message: "Show me laptops" }
 * 2. Spring parses the JSON body into a ChatRequest object (@RequestBody)
 * 3. Controller calls chatService.chat() → Claude processes → tools called → response generated
 * 4. Controller wraps response in ChatResponse DTO
 * 5. Spring converts ChatResponse to JSON → sent back to React
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    /**
     * POST /api/chat — Send a message to the AI shopping assistant.
     *
     * @RequestBody: Tells Spring to read the HTTP request body and deserialize
     * the JSON into a ChatRequest object. Spring uses Jackson for this.
     *
     * ResponseEntity<ChatResponse>: Gives us full control over the HTTP response.
     * We can set status codes, headers, etc. ResponseEntity.ok() = 200 OK.
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("Received chat request from session '{}'", request.getSessionId());

        // Validate input
        if (request.getSessionId() == null || request.getSessionId().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ChatResponse(null, "Session ID is required.", LocalDateTime.now().toString())
            );
        }
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new ChatResponse(request.getSessionId(), "Message cannot be empty.", LocalDateTime.now().toString())
            );
        }

        // Process the message through Claude
        String response = chatService.chat(request.getSessionId(), request.getMessage());

        return ResponseEntity.ok(new ChatResponse(
                request.getSessionId(),
                response,
                LocalDateTime.now().toString()
        ));
    }

    /**
     * GET /api/chat/health — Simple health check endpoint.
     *
     * Useful for:
     * - Verifying the gateway is running
     * - Load balancer health checks
     * - Frontend connection testing
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AI Shopping Gateway is running!");
    }
}
