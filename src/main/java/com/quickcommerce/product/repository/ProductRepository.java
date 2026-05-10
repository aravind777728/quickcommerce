package com.quickcommerce.product.repository;

/*
 * ============================================================
 * ProductRepository.java — Data Access Layer for Products
 * ============================================================
 */

import com.quickcommerce.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /*
     * Find all products belonging to a specific shop.
     * This is the main query for the "Products" page when
     * a customer clicks on a shop.
     *
     * Generated SQL: SELECT * FROM products WHERE shop_id = ?
     */
    List<Product> findByShopId(Long shopId);

    /*
     * Find available products in a shop (in stock).
     *
     * Generated SQL: SELECT * FROM products WHERE shop_id = ? AND available = ?
     */
    List<Product> findByShopIdAndAvailable(Long shopId, Boolean available);

    /*
     * Search products by name (case-insensitive partial match).
     * "Containing" → LIKE %keyword%
     * "IgnoreCase" → case-insensitive comparison
     *
     * Generated SQL: SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%keyword%')
     */
    List<Product> findByNameContainingIgnoreCase(String name);
}
