package com.quickcommerce.order.entity;

/*
 * ============================================================
 * OrderStatus.java — Order Status Enum
 * ============================================================
 *
 * Tracks the lifecycle of an order from placement to delivery:
 *
 *   PLACED → ACCEPTED → PICKED_UP → DELIVERED
 *                ↓
 *             REJECTED
 *                ↓
 *            CANCELLED
 *
 * FLOW EXPLANATION:
 *   1. Customer places order → status = PLACED
 *   2. Shopkeeper reviews:
 *      - Accepts → status = ACCEPTED (delivery partner can now see it)
 *      - Rejects → status = REJECTED
 *   3. Delivery partner picks up → status = PICKED_UP
 *   4. Delivery partner delivers → status = DELIVERED
 *   5. Customer can cancel before acceptance → status = CANCELLED
 *
 * ============================================================
 */
public enum OrderStatus {
    PLACED,         // Customer just placed the order
    ACCEPTED,       // Shopkeeper accepted the order
    REJECTED,       // Shopkeeper rejected the order
    PICKED_UP,      // Delivery partner picked up from shop
    DELIVERED,      // Delivery partner delivered to customer
    CANCELLED       // Customer cancelled the order
}
