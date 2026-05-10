package com.quickcommerce.security;

/*
 * ============================================================
 * JwtAuthenticationFilter.java — JWT Request Filter
 * ============================================================
 *
 * WHAT DOES THIS FILTER DO?
 * This filter runs on EVERY incoming HTTP request (before your controllers).
 * It checks if the request contains a valid JWT token and, if so,
 * sets up the security context so Spring Security knows who the user is.
 *
 * REQUEST FLOW:
 *   Client Request → JwtAuthenticationFilter → SecurityConfig → Controller
 *
 *   1. Client sends: GET /api/orders
 *      Headers: { "Authorization": "Bearer eyJhbGci..." }
 *
 *   2. This filter intercepts the request:
 *      a. Extracts the token from the Authorization header
 *      b. Validates the token (signature + expiration)
 *      c. Loads the user from the database
 *      d. Creates an Authentication object
 *      e. Stores it in the SecurityContext
 *
 *   3. Spring Security sees the SecurityContext has a valid user
 *      and allows the request to proceed to the controller.
 *
 * EXTENDS OncePerRequestFilter:
 * This guarantees the filter runs EXACTLY ONCE per request.
 * (Some servlet containers might call filters multiple times
 *  during internal forwards/redirects.)
 *
 * ============================================================
 */

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    /*
     * ========================================
     * doFilterInternal — The Core Logic
     * ========================================
     *
     * This method is called for EVERY HTTP request.
     * Here's the step-by-step logic:
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        /*
         * STEP 1: Extract the Authorization header.
         * The header looks like: "Bearer eyJhbGciOiJIUzI1NiJ9.xxx.yyy"
         * We need to remove "Bearer " to get just the token.
         */
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // If there's no Authorization header or it doesn't start with "Bearer ",
        // this request doesn't have a JWT. Let it pass through without authentication.
        // Public endpoints (like /api/auth/login) won't have this header.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        /*
         * STEP 2: Extract the JWT token (remove "Bearer " prefix).
         * "Bearer ".length() = 7, so we skip the first 7 characters.
         */
        jwt = authHeader.substring(7);

        try {
            /*
             * STEP 3: Extract the user's email from the token.
             * This also validates the token's signature.
             * If the token is invalid/tampered, this throws an exception.
             */
            userEmail = jwtUtil.extractEmail(jwt);

            /*
             * STEP 4: If we got an email AND no one is currently authenticated
             * in this request's security context...
             *
             * SecurityContextHolder stores the current user's authentication
             * for the duration of the request. If it's null, no user is
             * authenticated yet for this request.
             */
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                /*
                 * STEP 5: Load the full user details from the database.
                 * We need the user's authorities (roles) for authorization checks.
                 */
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                /*
                 * STEP 6: Validate the token.
                 * Checks that:
                 *   a. The email in the token matches the database user
                 *   b. The token hasn't expired
                 */
                if (jwtUtil.validateToken(jwt, userDetails)) {

                    /*
                     * STEP 7: Create an Authentication object.
                     * UsernamePasswordAuthenticationToken is Spring Security's
                     * way of representing an authenticated user.
                     *
                     * Parameters:
                     *   - userDetails: The authenticated user
                     *   - null: No credentials needed (we already verified the JWT)
                     *   - authorities: The user's roles (ROLE_CUSTOMER, etc.)
                     */
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    // Attach request details (IP address, session ID) to the auth token
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    /*
                     * STEP 8: Set the authentication in the SecurityContext.
                     * Now Spring Security knows this request is from an
                     * authenticated user with specific roles.
                     *
                     * Any @PreAuthorize checks or role-based access will work.
                     */
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // If token parsing fails (expired, tampered, invalid),
            // we simply don't authenticate. The request continues
            // as an anonymous (unauthenticated) request.
            // Spring Security will then check if the endpoint allows anonymous access.
            logger.error("JWT Authentication failed: " + e.getMessage());
        }

        /*
         * STEP 9: Continue the filter chain.
         * Pass the request to the next filter or to the controller.
         * This line MUST always be called, or the request stops here!
         */
        filterChain.doFilter(request, response);
    }
}
