package com.example.mcp_shopping.repository;

import com.example.mcp_shopping.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PRODUCT REPOSITORY — Data access layer for the "products" table.
 *
 * HOW SPRING DATA JPA WORKS:
 * You define an INTERFACE (not a class!) that extends JpaRepository.
 * Spring generates the implementation at runtime using dynamic proxies.
 *
 * JpaRepository<Product, Long> means:
 * - Product = the entity type this repository manages
 * - Long = the type of the primary key (Product.id is Long)
 *
 * You get these methods FOR FREE (inherited from JpaRepository):
 * - save(Product p) — INSERT or UPDATE
 * - findById(Long id) — SELECT by primary key
 * - findAll() — SELECT * FROM products
 * - deleteById(Long id) — DELETE by primary key
 * - count() — SELECT COUNT(*)
 * - existsById(Long id) — SELECT EXISTS
 *
 * QUERY DERIVATION — The Magic:
 * Spring parses method names and generates SQL automatically:
 * - "findBy" → SELECT ... WHERE
 * - "NameContaining" → name LIKE '%keyword%'
 * - "IgnoreCase" → LOWER(name) LIKE LOWER('%keyword%')
 * - "And" → AND
 *
 * So: findByCategoryAndNameContainingIgnoreCase("Electronics", "mac")
 * becomes: SELECT * FROM products WHERE category = 'Electronics'
 *          AND LOWER(name) LIKE LOWER('%mac%')
 *
 * You write ZERO SQL. Spring handles it all.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Find products whose name contains the keyword (case-insensitive).
     * Example: keyword="air" matches "AirPods Pro", "Air Max 90", "Air Fryer"
     */
    List<Product> findByNameContainingIgnoreCase(String keyword);

    /**
     * Find all products in a specific category.
     * Example: category="Electronics" returns MacBook, iPhone, AirPods, etc.
     */
    List<Product> findByCategory(String category);

    /**
     * Find products matching BOTH category AND keyword.
     * Example: category="Electronics", keyword="mac" → only MacBook Pro
     */
    List<Product> findByCategoryAndNameContainingIgnoreCase(String category, String keyword);
}
