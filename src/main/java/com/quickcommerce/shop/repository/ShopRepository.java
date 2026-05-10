package com.quickcommerce.shop.repository;

/*
 * ============================================================
 * ShopRepository.java — Data Access Layer for Shops
 * ============================================================
 *
 * Similar to UserRepository, this provides database operations
 * for the Shop entity. Spring Data JPA generates all the SQL
 * from the method names.
 *
 * ============================================================
 */

import com.quickcommerce.shop.entity.Shop;
import com.quickcommerce.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {

    /*
     * Find the shop owned by a specific user.
     * Each shopkeeper should have at most one shop.
     *
     * Generated SQL: SELECT * FROM shops WHERE owner_id = ?
     */
    Optional<Shop> findByOwner(User owner);

    /*
     * Find a shop by owner's user ID.
     * Useful when you only have the user ID (from JWT token).
     *
     * Generated SQL: SELECT * FROM shops WHERE owner_id = ?
     */
    Optional<Shop> findByOwnerId(Long ownerId);

    /*
     * Check if a shopkeeper already has a shop.
     *
     * Generated SQL: SELECT COUNT(*) > 0 FROM shops WHERE owner_id = ?
     */
    Boolean existsByOwnerId(Long ownerId);

    /*
     * Find all active shops.
     * Customers should only see active shops.
     *
     * Generated SQL: SELECT * FROM shops WHERE active = ?
     */
    List<Shop> findByActive(Boolean active);
}
