package com.quickcommerce.auth.controller;

import com.quickcommerce.auth.dto.AuthResponse;
import com.quickcommerce.auth.dto.LoginRequest;
import com.quickcommerce.auth.dto.RegisterRequest;
import com.quickcommerce.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/*
 * AuthController — Handles Registration and Login HTTP Requests
 *
 * @RestController = @Controller + @ResponseBody
 *   @Controller: Marks this as a Spring MVC controller
 *   @ResponseBody: All return values are serialized to JSON automatically
 *
 * @RequestMapping("/api/auth"): All endpoints in this controller
 *   start with /api/auth. So register is /api/auth/register.
 *
 * @CrossOrigin: Allows requests from any origin (needed for
 *   frontend on different port during development).
 *
 * ENDPOINTS:
 *   POST /api/auth/register — Create a new account
 *   POST /api/auth/login    — Login and get JWT token
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /*
     * POST /api/auth/register
     *
     * @PostMapping: Maps HTTP POST requests to this method.
     * @Valid: Triggers validation of the RegisterRequest DTO.
     *   If @NotBlank or @Email validations fail, Spring returns 400 Bad Request.
     * @RequestBody: Tells Spring to deserialize the JSON request body
     *   into a RegisterRequest object.
     *
     * ResponseEntity<AuthResponse>: Wraps the response with HTTP status code.
     *   HttpStatus.CREATED (201) = resource was created successfully.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /*
     * POST /api/auth/login
     *
     * Returns JWT token if credentials are valid.
     * HttpStatus.OK (200) = request was successful.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}
