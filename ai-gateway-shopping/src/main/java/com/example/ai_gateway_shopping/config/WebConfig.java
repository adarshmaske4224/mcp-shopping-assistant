package com.example.ai_gateway_shopping.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WEB CONFIGURATION — CORS (Cross-Origin Resource Sharing) setup.
 *
 * THE PROBLEM THIS SOLVES:
 * Browsers enforce a "Same-Origin Policy" — JavaScript on page A can only
 * make HTTP requests to page A's domain. Without CORS config:
 *
 *   React (localhost:3000) → fetch("http://localhost:8080/api/chat")
 *   ❌ BLOCKED by browser: "Origin localhost:3000 is not allowed"
 *
 * With CORS config:
 *   React (localhost:3000) → fetch("http://localhost:8080/api/chat")
 *   ✅ ALLOWED: Server says "I trust requests from localhost:3000"
 *
 * HOW CORS WORKS (simplified):
 * 1. Browser sends a "preflight" OPTIONS request before the actual request
 * 2. Server responds with "Access-Control-Allow-Origin: http://localhost:3000"
 * 3. Browser sees the response header matches the origin → allows the request
 * 4. Actual POST/GET request is sent
 *
 * This is a BROWSER security feature. Tools like cURL or Postman ignore CORS
 * entirely — they're not browsers and don't enforce the same-origin policy.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                    // Apply to all /api/ routes
                .allowedOrigins("http://localhost:3000",   // React dev server
                                "http://localhost:5173")   // Vite dev server (just in case)
                .allowedMethods("GET", "POST", "DELETE", "OPTIONS")
                .allowedHeaders("*")                       // Allow any request header
                .allowCredentials(true);                   // Allow cookies/auth headers
    }
}
