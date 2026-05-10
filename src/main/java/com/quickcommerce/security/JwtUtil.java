package com.quickcommerce.security;

/*
 * ============================================================
 * JwtUtil.java — JWT Token Utility Class
 * ============================================================
 *
 * WHAT IS JWT?
 * JWT = JSON Web Token. It's a compact, URL-safe token format
 * used for stateless authentication.
 *
 * A JWT has 3 parts separated by dots:
 *   HEADER.PAYLOAD.SIGNATURE
 *
 * Example: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGdtYWlsLmNvbSJ9.abc123
 *
 *   HEADER:    Contains the algorithm used (HS256)
 *   PAYLOAD:   Contains claims (user email, role, expiration time)
 *   SIGNATURE: Cryptographic signature to verify the token wasn't tampered with
 *
 * JWT FLOW:
 *   1. User logs in with email + password
 *   2. Server verifies credentials
 *   3. Server creates a JWT containing the user's email
 *   4. Server sends the JWT to the client
 *   5. Client stores the JWT (usually in localStorage)
 *   6. For every subsequent request, client sends: Authorization: Bearer <JWT>
 *   7. Server validates the JWT signature and extracts the user info
 *   8. No session stored on server! (STATELESS)
 *
 * WHY STATELESS?
 * In traditional session-based auth, the server stores session data.
 * With JWT, the token itself contains all needed info.
 * This makes your API easily scalable — any server can validate the token.
 *
 * ============================================================
 */

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/*
 * @Component: Marks this class as a Spring-managed bean.
 * Spring will automatically create ONE instance of this class
 * and make it available for injection wherever needed.
 *
 * The difference between @Component, @Service, @Repository, @Controller:
 *   - They ALL do the same thing (register a bean in Spring)
 *   - The difference is SEMANTIC (readability/intent):
 *     @Component  → generic component
 *     @Service    → business logic layer
 *     @Repository → data access layer
 *     @Controller → web/API layer
 */
@Component
public class JwtUtil {

    /*
     * @Value: Injects a value from application.properties.
     * "${jwt.secret}" reads the jwt.secret property.
     * "${jwt.expiration}" reads the jwt.expiration property.
     *
     * This is how you externalize configuration — instead of
     * hardcoding values, you put them in properties files.
     */
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /*
     * ========================================
     * GET THE SIGNING KEY
     * ========================================
     * Converts the secret string into a cryptographic key.
     * This key is used to both SIGN and VERIFY JWT tokens.
     *
     * Keys.hmacShaKeyFor() creates an HMAC-SHA key,
     * which is used with the HS256 algorithm.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
            java.util.Base64.getEncoder().encodeToString(secret.getBytes())
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /*
     * ========================================
     * GENERATE A JWT TOKEN
     * ========================================
     * Creates a new JWT token for a user after successful login.
     *
     * The token contains:
     *   - subject: The user's email (used to identify them)
     *   - role: The user's role (CUSTOMER, SHOPKEEPER, etc.)
     *   - issuedAt: When the token was created
     *   - expiration: When the token expires
     *   - signature: Cryptographic proof the token is genuine
     *
     * @param email The user's email address
     * @param role  The user's role
     * @return A signed JWT token string
     */
    public String generateToken(String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role); // Store the role as a custom claim

        return Jwts.builder()
                .claims(claims)                                         // Add custom claims
                .subject(email)                                         // Set the subject (who the token is for)
                .issuedAt(new Date(System.currentTimeMillis()))         // Token creation time
                .expiration(new Date(System.currentTimeMillis() + expiration)) // Token expiry time
                .signWith(getSigningKey())                              // Sign with our secret key
                .compact();                                             // Build the token string
    }

    /*
     * ========================================
     * EXTRACT EMAIL FROM TOKEN
     * ========================================
     * Parses the JWT and extracts the subject (email).
     * This is used by the JwtAuthenticationFilter to identify
     * the user making the request.
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /*
     * ========================================
     * EXTRACT ROLE FROM TOKEN
     * ========================================
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /*
     * ========================================
     * EXTRACT EXPIRATION DATE
     * ========================================
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /*
     * ========================================
     * GENERIC CLAIM EXTRACTOR
     * ========================================
     * A helper method that extracts any claim from the token.
     * Uses Java's Function interface for flexibility.
     *
     * T is a generic type — it can return String, Date, or any type
     * depending on which claim you're extracting.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /*
     * ========================================
     * PARSE ALL CLAIMS
     * ========================================
     * Parses the JWT token and extracts ALL claims.
     * This also VERIFIES the signature — if the token was
     * tampered with, this throws an exception.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())    // Verify with our secret key
                .build()
                .parseSignedClaims(token)       // Parse the token
                .getPayload();                  // Get the claims (payload)
    }

    /*
     * ========================================
     * CHECK IF TOKEN IS EXPIRED
     * ========================================
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /*
     * ========================================
     * VALIDATE TOKEN
     * ========================================
     * A token is valid if:
     *   1. The email in the token matches the UserDetails email
     *   2. The token has not expired
     *
     * This is called by JwtAuthenticationFilter on EVERY request.
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String email = extractEmail(token);
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}
