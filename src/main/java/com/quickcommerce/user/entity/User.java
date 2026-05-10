package com.quickcommerce.user.entity;

/*
 * ============================================================
 * User.java — User Entity (Maps to 'users' table in MySQL)
 * ============================================================
 *
 * WHAT IS AN ENTITY?
 * An entity is a Java class that maps to a DATABASE TABLE.
 * Each instance of this class represents ONE ROW in the table.
 * Each field in this class represents ONE COLUMN in the table.
 *
 * JPA (Java Persistence API) + Hibernate will automatically:
 *   1. Create the 'users' table based on this class
 *   2. Map Java fields to SQL columns
 *   3. Handle all CRUD operations
 *
 * ANNOTATIONS EXPLAINED BELOW:
 * ============================================================
 */

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity                     // Marks this class as a JPA entity → maps to a database table
@Table(name = "users")      // Specifies the table name. We use "users" because "user" is
                            // a reserved keyword in MySQL and would cause errors!

@Getter                     // Lombok: auto-generates getter methods for ALL fields
@Setter                     // Lombok: auto-generates setter methods for ALL fields
@NoArgsConstructor          // Lombok: generates an empty constructor → User()
                            // JPA REQUIRES a no-arg constructor to create entity instances
@AllArgsConstructor         // Lombok: generates constructor with ALL fields
@Builder                    // Lombok: enables the Builder pattern for cleaner object creation
                            // Example: User.builder().name("John").email("john@mail.com").build()
public class User {

    /*
     * @Id: Marks this field as the PRIMARY KEY of the table.
     * Every entity MUST have exactly one @Id field.
     *
     * @GeneratedValue(strategy = GenerationType.IDENTITY):
     * Tells the database to AUTO-INCREMENT this value.
     * When you save a new User, MySQL will automatically assign
     * the next available ID (1, 2, 3, ...).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * @NotBlank: Validation annotation — field cannot be null or empty.
     * If someone sends { "name": "" }, the server returns a 400 error.
     *
     * @Size: Sets min/max length constraints.
     *
     * @Column: Customizes the database column properties.
     *   - nullable = false: This column CANNOT be NULL in the database
     */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false)
    private String name;

    /*
     * @Email: Validates that the value is a proper email format.
     * "john@" would fail, "john@gmail.com" would pass.
     *
     * unique = true: Creates a UNIQUE constraint in the database.
     * No two users can have the same email address.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Column(nullable = false, unique = true)
    private String email;

    /*
     * This stores the HASHED password, not the plain text!
     * We use BCrypt to hash passwords before saving.
     * Never store plain text passwords — that's a security disaster.
     */
    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password;

    /*
     * @Enumerated(EnumType.STRING):
     * Stores the enum value as a STRING in the database.
     * So the column will contain "CUSTOMER", "SHOPKEEPER", etc.
     *
     * DO NOT use EnumType.ORDINAL (stores as 0, 1, 2...).
     * If you reorder the enum values, all your data breaks!
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /*
     * @Column with columnDefinition:
     * Sets the default value at the database level.
     * New users are active by default. Admins can suspend them.
     */
    @Builder.Default
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean active = true;

    /*
     * Phone number is optional — not every user provides one.
     * The nullable = true is actually the default, but we specify
     * it explicitly for clarity.
     */
    @Column(nullable = true)
    private String phone;
}
