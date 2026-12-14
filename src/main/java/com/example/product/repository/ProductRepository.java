package com.example.product.repository;

import com.example.product.Product;

import java.util.List;
import java.util.Optional;

/**
 * TODO: Implement an in-memory repository containing at least seven products.
 * Include several categories and both available and unavailable products.
 *
 * After completing product.proto, import the generated Product message and
 * implement the methods below.
 */
public class ProductRepository {

    // TODO: Store products in an appropriate collection.
    private final List<Product> products = List.of(
            createProduct(1, "Wireless Mouse", "Wireless optical mouse",
                    24.99, true, "Electronics", 4.5f),
            createProduct(2, "USB-C Hub", "Four-port USB-C hub",
                    39.99, false, "Electronics", 4.2f),
            createProduct(3, "Java Basics", "Introduction to Java programming",
                    29.90, true, "Books", 4.8f),
            createProduct(4, "Desk Lamp", "Adjustable LED desk lamp",
                    34.50, true, "Home", 4.4f),
            createProduct(5, "Coffee Mug", "Ceramic mug",
                    12.75, false, "Home", 4.0f),
            createProduct(6, "Laptop Sleeve", "Protective 15-inch sleeve",
                    19.99, true, "Accessories", 4.6f),
            createProduct(7, "Cable Organizer", "Reusable cable ties",
                    8.99, true, "Accessories", 4.3f)
    );

    public Optional<Product> findById(int productId) {
        // TODO: Find and return a product by its ID.
        return products.stream()
                .filter(product -> product.getProductId() == productId)
                .findFirst();
    }

    public List<Product> findAll() {
        // TODO: Return all products.
        return products;
    }

    public List<Product> findAvailable() {
        // TODO: Return only products whose available field is true.
        return products.stream()
                .filter(Product::getAvailable)
                .toList();
    }

    private static Product createProduct(int id, String name, String description,
                                         double price, boolean available,
                                         String category, float rating) {
        return Product.newBuilder()
                .setProductId(id)
                .setName(name)
                .setDescription(description)
                .setPrice(price)
                .setAvailable(available)
                .setCategory(category)
                .setRating(rating)
                .build();
    }
}