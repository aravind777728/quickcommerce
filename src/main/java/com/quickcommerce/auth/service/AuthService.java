package com.quickcommerce.auth.service;

import com.quickcommerce.auth.dto.AuthResponse;
import com.quickcommerce.auth.dto.LoginRequest;
import com.quickcommerce.auth.dto.RegisterRequest;
import com.quickcommerce.exception.BadRequestException;
import com.quickcommerce.security.JwtUtil;
import com.quickcommerce.user.entity.Role;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/*
 * AuthService — Handles Registration and Login Logic
 *
 * REGISTRATION FLOW:
 *   1. Check if email already exists
 *   2. Validate the role
 *   3. Hash the password with BCrypt
 *   4. Save user to database
 *   5. Generate JWT token
 *   6. Return token + user details
 *
 * LOGIN FLOW:
 *   1. AuthenticationManager verifies email + password
 *   2. If valid → generate JWT token
 *   3. Return token + user details
 *   4. If invalid → Spring Security throws AuthenticationException
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        // Check if email is already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered: " + request.getEmail());
        }

        // Parse and validate the role
        Role role;
        try {
            role = Role.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + request.getRole()
                + ". Valid roles: CUSTOMER, SHOPKEEPER, DELIVERY_PARTNER");
        }

        // Prevent self-registration as ADMIN
        if (role == Role.ADMIN) {
            throw new BadRequestException("Cannot register as ADMIN. Contact system administrator.");
        }

        // Build the User entity with hashed password
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .phone(request.getPhone())
                .active(true)
                .build();

        // Save to database (Hibernate generates the INSERT SQL)
        User savedUser = userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getEmail(), savedUser.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .userId(savedUser.getId())
                .message("Registration successful!")
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager verifies credentials using
        // CustomUserDetailsService + BCryptPasswordEncoder
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // If we reach here, authentication was successful
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!user.getActive()) {
            throw new BadRequestException("Your account has been suspended. Contact admin.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .userId(user.getId())
                .message("Login successful!")
                .build();
    }
}
