package com.quickcommerce.user.entity;

/*
 * ============================================================
 * Role.java — User Role Enum
 * ============================================================
 *
 * WHAT IS AN ENUM?
 * An enum (enumeration) is a special Java type that represents
 * a FIXED SET of constants. Think of it as a dropdown with
 * predefined options.
 *
 * WHY USE AN ENUM FOR ROLES?
 * Instead of storing roles as plain strings like "admin", "customer"
 * (which are error-prone — you might type "Admin" or "ADMIN"),
 * enums give you compile-time safety. If you misspell a role name,
 * the compiler catches it immediately.
 *
 * OUR ROLES:
 *   - ADMIN: Platform administrator (manages everything)
 *   - CUSTOMER: End user who browses and orders
 *   - SHOPKEEPER: Local shop owner who lists products
 *   - DELIVERY_PARTNER: Person who delivers orders
 *
 * HOW IT'S STORED IN THE DATABASE:
 * We use @Enumerated(EnumType.STRING) on the User entity field,
 * which stores the role as a STRING in the database column.
 * So the DB column will contain "ADMIN", "CUSTOMER", etc.
 * (Not 0, 1, 2 which would be EnumType.ORDINAL — avoid that!)
 *
 * ============================================================
 */
public enum Role {
    ADMIN,
    CUSTOMER,
    SHOPKEEPER,
    DELIVERY_PARTNER
}
