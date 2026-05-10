package com.quickcommerce.auth.dto;

/*
 * ============================================================
 * RegisterRequest.java — DTO for User Registration
 * ============================================================
 *
 * WHAT IS A DTO?
 * DTO = Data Transfer Object.
 * It's a simple object that carries data between the client
 * and the server. DTOs are NOT entities — they don't map to
 * database tables.
 *
 * WHY USE DTOs INSTEAD OF ENTITIES?
 *   1. SECURITY: You don't want to expose all entity fields
 *      (like password hash) in API responses.
 *   2. FLEXIBILITY: The API request/response shape can differ
 *      from the database shape.
 *   3. VALIDATION: You can add request-specific validations
 *      that don't belong on the entity.
 *   4. CLEAN ARCHITECTURE: Separates API contract from DB schema.
 *
 * This DTO represents the data a user sends to register.
 *
 * ============================================================
 */

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
 * @Data — Lombok's all-in-one annotation.
 * It combines:
 *   @Getter + @Setter + @ToString + @EqualsAndHashCode + @RequiredArgsConstructor
 *
 * Perfect for DTOs where you need all basic methods.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    /*
     * Role is a String in the DTO, not the Role enum.
     * This makes the API easier for frontend developers.
     * We convert it to the Role enum in the service layer.
     *
     * Valid values: "CUSTOMER", "SHOPKEEPER", "DELIVERY_PARTNER"
     * (ADMIN accounts are created manually or seeded)
     */
    @NotBlank(message = "Role is required")
    private String role;

    private String phone;
}
