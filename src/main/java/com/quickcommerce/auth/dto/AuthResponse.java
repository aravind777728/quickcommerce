package com.quickcommerce.auth.dto;

/*
 * ============================================================
 * AuthResponse.java — DTO for Authentication Response
 * ============================================================
 *
 * After successful login or registration, the server sends
 * this response containing the JWT token and user details.
 *
 * The frontend stores the JWT token (usually in localStorage)
 * and sends it with every subsequent API request in the
 * Authorization header: "Bearer <token>"
 *
 * ============================================================
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;       // The JWT token
    private String name;        // User's name (for displaying in UI)
    private String email;       // User's email
    private String role;        // User's role (CUSTOMER, SHOPKEEPER, etc.)
    private Long userId;        // User's ID
    private String message;     // Success/error message
}
