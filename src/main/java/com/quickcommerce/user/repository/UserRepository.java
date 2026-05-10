package com.quickcommerce.user.repository;

/*
 * ============================================================
 * UserRepository.java — Data Access Layer for Users
 * ============================================================
 *
 * WHAT IS A REPOSITORY?
 * A repository is an interface that provides methods to perform
 * database operations (CRUD: Create, Read, Update, Delete)
 * WITHOUT writing any SQL.
 *
 * HOW DOES IT WORK?
 * By extending JpaRepository<User, Long>, Spring Data JPA
 * automatically provides these methods (for FREE!):
 *   - save(user)          → INSERT or UPDATE
 *   - findById(id)        → SELECT WHERE id = ?
 *   - findAll()           → SELECT * FROM users
 *   - deleteById(id)      → DELETE WHERE id = ?
 *   - count()             → SELECT COUNT(*) FROM users
 *   ...and many more!
 *
 * JpaRepository<User, Long>:
 *   - User: The entity type this repository manages
 *   - Long: The type of the entity's primary key (@Id field)
 *
 * CUSTOM QUERY METHODS (MAGIC!):
 * Spring Data JPA can generate SQL queries from METHOD NAMES.
 * When you write: findByEmail(String email)
 * Spring automatically generates: SELECT * FROM users WHERE email = ?
 *
 * This is called "Query Derivation" — one of Spring Data's most
 * powerful features!
 *
 * ANNOTATION:
 * @Repository is technically optional here because Spring Data JPA
 * automatically detects interfaces extending JpaRepository.
 * But we include it for clarity — it tells other developers
 * "this is the data access layer."
 *
 * ============================================================
 */

import com.quickcommerce.user.entity.Role;
import com.quickcommerce.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /*
     * Find a user by their email address.
     * Returns Optional<User> because the user might not exist.
     *
     * Optional is Java's way of handling "might be null" values.
     * Instead of returning null (which can cause NullPointerException),
     * Optional forces you to handle the "not found" case explicitly.
     *
     * Generated SQL: SELECT * FROM users WHERE email = ?
     */
    Optional<User> findByEmail(String email);

    /*
     * Check if a user with this email already exists.
     * Useful during registration to prevent duplicate accounts.
     *
     * Generated SQL: SELECT COUNT(*) > 0 FROM users WHERE email = ?
     */
    Boolean existsByEmail(String email);

    /*
     * Find all users with a specific role.
     * Example: findByRole(Role.DELIVERY_PARTNER) returns all delivery partners.
     *
     * Generated SQL: SELECT * FROM users WHERE role = ?
     */
    List<User> findByRole(Role role);

    /*
     * Find all active or inactive users.
     * Useful for admin dashboard to see suspended users.
     *
     * Generated SQL: SELECT * FROM users WHERE active = ?
     */
    List<User> findByActive(Boolean active);
}
