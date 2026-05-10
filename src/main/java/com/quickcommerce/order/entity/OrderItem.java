package com.quickcommerce.order.entity;

/*
 * ============================================================
 * OrderItem.java — Order Item Entity (Maps to 'order_items' table)
 * ============================================================
 *
 * Each OrderItem represents ONE product line in an order.
 * For example, if a customer orders:
 *   - 2x Milk
 *   - 3x Bread
 *
 * That creates 2 OrderItem records:
 *   { product: Milk, quantity: 2, price: 50.00 }
 *   { product: Bread, quantity: 3, price: 30.00 }
 *
 * WHY STORE PRICE HERE?
 * We store the price at the time of ordering because
 * the product's price might change later. We want to
 * preserve the historical price the customer actually paid.
 *
 * ============================================================
 */

import com.quickcommerce.product.entity.Product;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * @ManyToOne + @JoinColumn:
     * Many order items belong to ONE order.
     * The 'order_id' column is the foreign key.
     *
     * @JsonIgnore:
     * Prevents infinite recursion when serializing to JSON!
     * Without this, Jackson would try to serialize:
     *   Order → OrderItems → Order → OrderItems → ... (infinite loop!)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore
    private Order order;

    /*
     * The product that was ordered.
     * We store a reference to the product for tracking.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /*
     * How many units of this product were ordered.
     */
    @Column(nullable = false)
    private Integer quantity;

    /*
     * The price PER UNIT at the time of ordering.
     * This is a snapshot — even if the product price changes later,
     * this record preserves what the customer actually paid.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
}
