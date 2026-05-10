package com.quickcommerce.order.entity;

/*
 * ============================================================
 * Order.java — Order Entity (Maps to 'orders' table)
 * ============================================================
 *
 * Represents a customer's order from a specific shop.
 *
 * KEY DESIGN DECISIONS:
 *   1. Each order is from ONE shop only.
 *      (If a customer orders from multiple shops,
 *       they get multiple orders — like Zomato/Swiggy)
 *
 *   2. An order contains multiple OrderItems
 *      (one-to-many relationship)
 *
 *   3. The delivery_partner_id is nullable because
 *      a delivery partner is assigned AFTER the order is accepted
 *
 * DATABASE RELATIONSHIPS:
 *   orders.customer_id → users.id (Many-to-One)
 *   orders.shop_id → shops.id (Many-to-One)
 *   orders.delivery_partner_id → users.id (Many-to-One, nullable)
 *   orders ← order_items (One-to-Many)
 *
 * ============================================================
 */

import com.quickcommerce.shop.entity.Shop;
import com.quickcommerce.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")     // "order" is a SQL reserved keyword, so we use "orders"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * The CUSTOMER who placed this order.
     * Many orders can be placed by one customer.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    /*
     * The SHOP this order is from.
     * A shop can receive many orders.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    /*
     * The DELIVERY PARTNER assigned to deliver this order.
     * This is NULL when the order is first placed.
     * Admin or system assigns a delivery partner later.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_partner_id", nullable = true)
    private User deliveryPartner;

    /*
     * @OneToMany — RELATIONSHIP ANNOTATION
     * =====================================
     * This means: "One order has Many order items"
     *
     * mappedBy = "order":
     *   Tells JPA that the OrderItem entity owns the relationship.
     *   The "order" field in OrderItem class has the @ManyToOne + @JoinColumn.
     *   This side (Order) is just the "inverse" / "read" side.
     *
     * cascade = CascadeType.ALL:
     *   When you save/delete an Order, all its OrderItems are also saved/deleted.
     *   Without this, you'd have to manually save each OrderItem.
     *
     * orphanRemoval = true:
     *   If an OrderItem is removed from this list, it's deleted from the database.
     *
     * fetch = FetchType.EAGER:
     *   Load order items immediately when loading the order.
     *   We use EAGER here because we almost always need the items with the order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    /*
     * Total price of the entire order (sum of all items).
     * Calculated when the order is placed.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    /*
     * Order status tracking — uses our OrderStatus enum.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    /*
     * Timestamps for tracking when events happened.
     * LocalDateTime is the modern Java date/time API (Java 8+).
     */
    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Column
    private String deliveryAddress;

    /*
     * @PrePersist — JPA LIFECYCLE CALLBACK
     * =====================================
     * This method runs AUTOMATICALLY just before JPA saves
     * this entity to the database for the FIRST time.
     *
     * We use it to:
     *   1. Set the order date to NOW
     *   2. Set the initial status to PLACED
     *
     * This ensures these fields are always set correctly
     * without relying on the caller to remember.
     */
    @PrePersist
    protected void onCreate() {
        this.orderDate = LocalDateTime.now();
        if (this.status == null) {
            this.status = OrderStatus.PLACED;
        }
    }
}
