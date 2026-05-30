# 🛒 AI Shopping Assistant with MCP + Gemini

An AI-powered shopping assistant where Google Gemini acts as the brain, calling shopping tools (search, cart, orders, inventory, invoices) exposed via the **Model Context Protocol (MCP)**.

## Architecture

```
React (Phase 2)  →  AI Gateway (:8080)  →  Gemini API  →  MCP Server (:8081)  →  PostgreSQL
                    (MCP Client)            (Google)        (MCP Tools via SSE)     (shopdb)
```

| App | Port | Role |
|-----|------|------|
| `mcp-shopping` | 8081 | MCP Server — owns database & exposes 7 shopping tools |
| `ai-gateway-shopping` | 8080 | AI Gateway — connects Gemini to MCP tools, serves REST API |

## MCP Tools Available

| Tool | Description |
|------|-------------|
| `searchProducts` | Search products by keyword and/or category |
| `addToCart` | Add a product to the shopping cart |
| `removeFromCart` | Remove a product from the cart |
| `viewCart` | View cart contents with totals |
| `placeOrder` | Place an order from cart contents |
| `checkInventory` | Check stock status of a product |
| `generateInvoice` | Generate a tax invoice for an order |

## Prerequisites

- **Java 17+**
- **PostgreSQL** running locally
- **Google Gemini API Key** (FREE! Get it at [aistudio.google.com](https://aistudio.google.com))

## Setup

### 1. Create the database

```sql
CREATE DATABASE shopdb;
```

### 2. Set your API key

```bash
export GEMINI_API_KEY=AIzaSy...your-key-here
```

### 3. Start the MCP Server (first!)

```bash
cd mcp-shopping
./mvnw spring-boot:run
```

Wait until you see "Started McpShoppingApplication" and "Seeded 25 products".

### 4. Start the AI Gateway

```bash
cd ai-gateway-shopping
./mvnw spring-boot:run
```

Wait until you see "Started AiGatewayShoppingApplication".

### 5. Test with cURL

```bash
# Search for products
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","message":"Show me all electronics"}'

# Add to cart
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","message":"Add the MacBook Pro to my cart"}'

# View cart
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","message":"What is in my cart?"}'

# Place order
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","message":"Place my order, ship to 42 Wallaby Way, Sydney"}'

# Generate invoice
curl -s -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","message":"Generate an invoice for my order"}'
```

## Tech Stack

- **Backend**: Java 17, Spring Boot 4.0.6
- **AI**: Spring AI 2.0.0-M6, Gemini 2.0 Flash (Google — FREE tier)
- **Protocol**: Model Context Protocol (MCP) over SSE
- **Database**: PostgreSQL
- **Frontend**: React (Phase 2)
