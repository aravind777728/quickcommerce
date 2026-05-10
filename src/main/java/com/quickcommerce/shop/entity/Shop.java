package com.quickcommerce.shop.entity;

/*
 * ============================================================
 * Shop.java — Shop Entity (Maps to 'shops' table)
 * ============================================================
 *
 * Each local shopkeeper can create ONE shop on the platform.
 * A shop has a name, address, and is OWNED by a User with the
 * SHOPKEEPER role.
 *
 * DATABASE RELATIONSHIP:
 *   shops.owner_id → users.id (Many-to-One)
 *   Many shops can exist, but each shop has ONE owner.
 *
 * ============================================================
 */

import com.quickcommerce.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "shops")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Shop name is required")
    @Column(nullable = false)
    private String shopName;

    @NotBlank(message = "Shop address is required")
    @Column(nullable = false)
    private String shopAddress;

    /*
     * @ManyToOne — RELATIONSHIP ANNOTATION
     * =====================================
     * This means: "Many shops can belong to One user"
     * (In practice, we restrict one shop per shopkeeper in our business logic,
     *  but the database relationship is still Many-to-One)
     *
     * fetch = FetchType.LAZY:
     *   - LAZY: Load the owner data ONLY when you access shop.getOwner()
     *   - EAGER: Load the owner data immediately when loading the shop
     *   - LAZY is preferred for performance — you don't always need the owner data
     *
     * @JoinColumn(name = "owner_id"):
     *   Specifies the FOREIGN KEY column name in the 'shops' table.
     *   This creates a column called 'owner_id' that references users.id
     *
     * nullable = false: Every shop MUST have an owner.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    /*
     * Optional description field for the shop.
     * Shopkeepers can describe what they sell.
     */
    @Column(length = 500)
    private String description;

    /*
     * Active status — admin can deactivate shops
     */
    @Builder.Default
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true;
}
