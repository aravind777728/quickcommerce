package com.quickcommerce.auth.dto;

/*
 * ============================================================
 * LoginRequest.java — DTO for User Login
 * ============================================================
 *
 * Contains only email and password — the minimum needed to log in.
 * The server validates these credentials against the database.
 *
 * ============================================================
 */

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}
