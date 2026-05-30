package com.example.mcp_shopping.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * PRODUCT ENTITY — Maps to the "products" table in PostgreSQL.
 *
 * WHY EACH ANNOTATION:
 * - @Entity: Tells JPA "this class represents a database table"
 * - @Table(name = "products"): Explicitly names the table. Without this,
 *   JPA would use the class name "Product" as the table name.
 * - @Data (Lombok): Auto-generates getters, setters, toString(), equals(), hashCode()
 *   at compile time. Saves us ~50 lines of boilerplate.
 * - @NoArgsConstructor: Generates a no-arg constructor. JPA REQUIRES this —
 *   it uses reflection to create entity instances from DB rows.
 * - @AllArgsConstructor: Generates a constructor with all fields. Useful for
 *   our DataSeeder when creating products.
 *
 * WHY BigDecimal FOR PRICE:
 * Never use double/float for money! floating-point math causes rounding errors:
 *   double result = 0.1 + 0.2; // = 0.30000000000000004 (NOT 0.3!)
 * BigDecimal does exact decimal arithmetic, which is critical for financial data.
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /**
     * @Id — marks this as the primary key
     * @GeneratedValue(IDENTITY) — tells PostgreSQL to auto-generate the ID
     * using its SERIAL/BIGSERIAL mechanism (auto-incrementing integer).
     * We never set this manually — the DB handles it.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column(nullable = false) — creates a NOT NULL constraint in the DB.
     * Every product MUST have a name. If you try to save a product without
     * a name, PostgreSQL will reject it with a constraint violation.
     */
    @Column(nullable = false)
    private String name;

    /**
     * @Column(length = 1000) — sets VARCHAR(1000) instead of the default 255.
     * Product descriptions can be longer than 255 characters.
     * We could also use @Lob for TEXT type, but VARCHAR(1000) is fine here.
     */
    @Column(length = 1000)
    private String description;

    /**
     * precision = 10, scale = 2 means NUMERIC(10,2) in PostgreSQL.
     * - Up to 10 total digits
     * - 2 digits after the decimal point
     * - Max value: 99,999,999.99 (more than enough for product prices)
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /**
     * Category for filtering. We use a simple String here.
     * In a larger app, you might use an @Enumerated type or a separate
     * Category entity with a @ManyToOne relationship.
     */
    @Column(nullable = false, length = 100)
    private String category;

    /**
     * How many units are available. Gets decremented when an order is placed.
     * We check this before adding to cart and again at checkout time
     * (stock could change between those two events).
     */
    @Column(nullable = false)
    private Integer stockQuantity;

    /**
     * Optional image URL. Used by the React frontend (Phase 2) to display
     * product images. Nullable because not every product might have an image.
     */
    @Column(length = 500)
    private String imageUrl;
}
