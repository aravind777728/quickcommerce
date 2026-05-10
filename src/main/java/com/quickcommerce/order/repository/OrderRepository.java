package com.quickcommerce.order.repository;

/*
 * ============================================================
 * OrderRepository.java — Data Access Layer for Orders
 * ============================================================
 */

import com.quickcommerce.order.entity.Order;
import com.quickcommerce.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /*
     * Find all orders placed by a specific customer.
     * Used in "My Orders" page.
     *
     * Generated SQL: SELECT * FROM orders WHERE customer_id = ? ORDER BY order_date DESC
     */
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);

    /*
     * Find all orders for a specific shop.
     * Used in shopkeeper's dashboard to see incoming orders.
     *
     * Generated SQL: SELECT * FROM orders WHERE shop_id = ? ORDER BY order_date DESC
     */
    List<Order> findByShopIdOrderByOrderDateDesc(Long shopId);

    /*
     * Find orders assigned to a specific delivery partner.
     * Used in delivery partner's dashboard.
     *
     * Generated SQL: SELECT * FROM orders WHERE delivery_partner_id = ?
     */
    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);

    /*
     * Find orders with a specific status.
     * Useful for finding all "PLACED" orders that need acceptance,
     * or all "ACCEPTED" orders that need delivery partners.
     *
     * Generated SQL: SELECT * FROM orders WHERE status = ?
     */
    List<Order> findByStatus(OrderStatus status);

    /*
     * Find orders for a shop with a specific status.
     *
     * Generated SQL: SELECT * FROM orders WHERE shop_id = ? AND status = ?
     */
    List<Order> findByShopIdAndStatus(Long shopId, OrderStatus status);
}
