package com.example.mcp_shopping.config;

import com.example.mcp_shopping.model.Product;
import com.example.mcp_shopping.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * DATA SEEDER — Populates the database with sample products on startup.
 *
 * HOW IT WORKS:
 * - @Component: Spring creates an instance of this class automatically
 * - CommandLineRunner: Spring Boot calls the run() method ONCE after the
 *   application context is fully initialized (all beans created, DB ready)
 * - We check if products already exist to avoid inserting duplicates
 *   on subsequent restarts (since we use PostgreSQL which persists data)
 *
 * WHY NOT use data.sql or import.sql?
 * - CommandLineRunner gives us programmatic control (conditionals, loops)
 * - We can check if data already exists before inserting
 * - Easier to maintain than raw SQL files
 * - For production, you'd use a migration tool like Flyway or Liquibase
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        // Only seed if the products table is empty
        // This prevents duplicate data on app restart
        if (productRepository.count() > 0) {
            log.info("Products already exist in database. Skipping seed.");
            return;
        }

        log.info("Seeding database with sample products...");

        List<Product> products = List.of(
                // ═══════════════════════════════════════════
                // ELECTRONICS — 5 products
                // ═══════════════════════════════════════════
                createProduct("MacBook Pro 14-inch",
                        "Apple M3 Pro chip, 18GB RAM, 512GB SSD. " +
                        "Stunning Liquid Retina XDR display with ProMotion technology.",
                        new BigDecimal("1999.99"), "Electronics", 25,
                        "https://store.storeimages.cdn-apple.com/macbook-pro.jpg"),

                createProduct("iPhone 15 Pro",
                        "A17 Pro chip, 6.1-inch Super Retina XDR display, " +
                        "48MP camera system with 5x optical zoom. Titanium design.",
                        new BigDecimal("999.99"), "Electronics", 50,
                        "https://store.storeimages.cdn-apple.com/iphone-15-pro.jpg"),

                createProduct("AirPods Pro 2nd Gen",
                        "Active noise cancellation, adaptive transparency, " +
                        "personalized spatial audio. USB-C charging case.",
                        new BigDecimal("249.00"), "Electronics", 100,
                        "https://store.storeimages.cdn-apple.com/airpods-pro.jpg"),

                createProduct("Sony WH-1000XM5",
                        "Industry-leading noise canceling headphones. " +
                        "30-hour battery, multipoint connection, speak-to-chat.",
                        new BigDecimal("348.00"), "Electronics", 35,
                        "https://electronics.sony.com/wh1000xm5.jpg"),

                createProduct("Samsung Galaxy S24 Ultra",
                        "6.8-inch QHD+ display, Snapdragon 8 Gen 3, " +
                        "200MP camera, S Pen included, titanium frame.",
                        new BigDecimal("1299.99"), "Electronics", 40,
                        "https://samsung.com/galaxy-s24-ultra.jpg"),

                // ═══════════════════════════════════════════
                // CLOTHING — 5 products
                // ═══════════════════════════════════════════
                createProduct("Nike Air Max 90",
                        "Iconic sneaker with visible Air cushioning. " +
                        "Leather and textile upper, rubber waffle outsole.",
                        new BigDecimal("130.00"), "Clothing", 75,
                        "https://nike.com/air-max-90.jpg"),

                createProduct("Levi's 501 Original Jeans",
                        "The original straight fit jean since 1873. " +
                        "100% cotton, button fly, sits at waist.",
                        new BigDecimal("69.50"), "Clothing", 120,
                        "https://levi.com/501-original.jpg"),

                createProduct("North Face Puffer Jacket",
                        "700-fill goose down, water-resistant DWR finish, " +
                        "stowable in its own pocket. Ultra-warm for winter.",
                        new BigDecimal("229.00"), "Clothing", 30,
                        "https://thenorthface.com/puffer.jpg"),

                createProduct("Ray-Ban Aviator Sunglasses",
                        "Classic aviator shape, gold metal frame, " +
                        "green G-15 polarized lenses, 100% UV protection.",
                        new BigDecimal("163.00"), "Clothing", 60,
                        "https://ray-ban.com/aviator.jpg"),

                createProduct("Adidas Ultraboost Running Shoes",
                        "Responsive BOOST midsole, Primeknit+ upper, " +
                        "Continental rubber outsole. Perfect for daily runs.",
                        new BigDecimal("190.00"), "Clothing", 55,
                        "https://adidas.com/ultraboost.jpg"),

                // ═══════════════════════════════════════════
                // HOME & KITCHEN — 5 products
                // ═══════════════════════════════════════════
                createProduct("Dyson V15 Detect Vacuum",
                        "Laser reveals microscopic dust, piezo sensor counts particles, " +
                        "HEPA filtration captures 99.99% of allergens. 60-min runtime.",
                        new BigDecimal("749.99"), "Home", 20,
                        "https://dyson.com/v15-detect.jpg"),

                createProduct("Instant Pot Duo 7-in-1",
                        "Pressure cooker, slow cooker, rice cooker, steamer, " +
                        "sauté pan, yogurt maker, warmer. 6-quart capacity.",
                        new BigDecimal("89.99"), "Home", 80,
                        "https://instantpot.com/duo.jpg"),

                createProduct("KitchenAid Artisan Stand Mixer",
                        "5-quart stainless steel bowl, 10 speeds, " +
                        "tilt-head design, includes flat beater, dough hook, wire whip.",
                        new BigDecimal("379.99"), "Home", 15,
                        "https://kitchenaid.com/artisan.jpg"),

                createProduct("Nespresso Vertuo Next",
                        "Centrifusion brewing technology, makes 5 coffee sizes, " +
                        "WiFi connected for firmware updates. Includes 12 capsule welcome pack.",
                        new BigDecimal("159.00"), "Home", 45,
                        "https://nespresso.com/vertuo-next.jpg"),

                createProduct("Philips Hue Starter Kit",
                        "4 smart LED bulbs + Hue Bridge. 16 million colors, " +
                        "voice control with Alexa/Google, app scheduling.",
                        new BigDecimal("199.99"), "Home", 55,
                        "https://philips-hue.com/starter-kit.jpg"),

                // ═══════════════════════════════════════════
                // BOOKS — 5 products
                // ═══════════════════════════════════════════
                createProduct("Clean Code by Robert C. Martin",
                        "A handbook of agile software craftsmanship. " +
                        "Learn to write code that is clean, readable, and maintainable.",
                        new BigDecimal("39.99"), "Books", 200,
                        "https://books.com/clean-code.jpg"),

                createProduct("Design Patterns: Gang of Four",
                        "Elements of Reusable Object-Oriented Software. " +
                        "The classic reference on software design patterns.",
                        new BigDecimal("49.99"), "Books", 150,
                        "https://books.com/design-patterns.jpg"),

                createProduct("Atomic Habits by James Clear",
                        "An easy & proven way to build good habits & break bad ones. " +
                        "#1 New York Times bestseller with over 15 million copies sold.",
                        new BigDecimal("16.99"), "Books", 300,
                        "https://books.com/atomic-habits.jpg"),

                createProduct("The Pragmatic Programmer",
                        "Your journey to mastery, 20th Anniversary Edition. " +
                        "Timeless advice on software development craft.",
                        new BigDecimal("44.99"), "Books", 100,
                        "https://books.com/pragmatic-programmer.jpg"),

                createProduct("System Design Interview by Alex Xu",
                        "An insider's guide to system design interviews. " +
                        "Covers rate limiters, URL shorteners, chat systems, and more.",
                        new BigDecimal("35.99"), "Books", 180,
                        "https://books.com/system-design.jpg"),

                // ═══════════════════════════════════════════
                // SPORTS & OUTDOORS — 5 products
                // ═══════════════════════════════════════════
                createProduct("Manduka PRO Yoga Mat",
                        "71-inch x 26-inch, 6mm thick, closed-cell surface " +
                        "prevents sweat from seeping in. Lifetime guarantee.",
                        new BigDecimal("120.00"), "Sports", 40,
                        "https://manduka.com/pro-mat.jpg"),

                createProduct("Fitbit Charge 6",
                        "Advanced health & fitness tracker with GPS, " +
                        "heart rate, stress management, sleep tracking. 7-day battery.",
                        new BigDecimal("159.95"), "Sports", 65,
                        "https://fitbit.com/charge6.jpg"),

                createProduct("Wilson Pro Staff Tennis Racket",
                        "Roger Federer's racket of choice. 97 sq in head, " +
                        "315g, braided graphite + Kevlar construction.",
                        new BigDecimal("249.00"), "Sports", 25,
                        "https://wilson.com/pro-staff.jpg"),

                createProduct("Hydro Flask 32oz Water Bottle",
                        "Double-wall vacuum insulation keeps drinks cold 24hrs, " +
                        "hot 12hrs. BPA-free, dishwasher safe, flex cap.",
                        new BigDecimal("44.95"), "Sports", 150,
                        "https://hydroflask.com/32oz.jpg"),

                createProduct("Coleman Sundome 4-Person Tent",
                        "Easy setup in 10 minutes, WeatherTec system with " +
                        "welded floors, 1 large door, 3 windows. Perfect for camping.",
                        new BigDecimal("79.99"), "Sports", 30,
                        "https://coleman.com/sundome.jpg")
        );

        productRepository.saveAll(products);
        log.info("✅ Seeded {} products into database!", products.size());
    }

    /**
     * Helper method to create a Product entity.
     * Using a helper method instead of the constructor because it's more readable
     * and less error-prone (you can see what each parameter means from the method signature).
     */
    private Product createProduct(String name, String description, BigDecimal price,
                                  String category, int stock, String imageUrl) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setCategory(category);
        p.setStockQuantity(stock);
        p.setImageUrl(imageUrl);
        return p;
    }
}
