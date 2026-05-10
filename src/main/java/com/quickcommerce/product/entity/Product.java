package com.quickcommerce.product.entity;

/*
 * ============================================================
 * Product.java — Product Entity (Maps to 'products' table)
 * ============================================================
 *
 * Each product belongs to a SHOP.
 * A shopkeeper adds products to their shop's inventory.
 * Customers browse and order these products.
 *
 * DATABASE RELATIONSHIP:
 *   products.shop_id → shops.id (Many-to-One)
 *   One shop has MANY products, but each product belongs to ONE shop.
 *
 * ============================================================
 */

import com.quickcommerce.shop.entity.Shop;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    /*
     * WHY BigDecimal INSTEAD OF double?
     * =================================
     * NEVER use double or float for money!
     * Floating point numbers have precision issues.
     * Example: 0.1 + 0.2 = 0.30000000000000004 (not 0.3!)
     *
     * BigDecimal provides EXACT decimal arithmetic,
     * which is essential for financial calculations.
     *
     * precision = 10: Total number of digits
     * scale = 2: Number of decimal places
     * So the max value is 99999999.99
     */
    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /*
     * Inventory quantity — how many units are in stock.
     * When a customer orders, this number decreases.
     */
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @Column(nullable = false)
    private Integer quantity;

    /*
     * @ManyToOne: Many products belong to One shop.
     * The 'shop_id' foreign key column links this product to its shop.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    /*
     * Optional image URL for the product.
     * In a real app, you'd upload images to a cloud storage
     * service (like AWS S3) and store the URL here.
     */
    @Column
    private String imageUrl;

    @Builder.Default
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean available = true;
}
