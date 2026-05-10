package com.quickcommerce.security;

/*
 * ============================================================
 * CustomUserDetailsService.java — Loads User Data for Spring Security
 * ============================================================
 *
 * WHAT IS UserDetailsService?
 * Spring Security needs to know HOW to load user data from your database.
 * UserDetailsService is the interface Spring Security uses for this.
 *
 * It has ONE method: loadUserByUsername(String username)
 * In our case, "username" is actually the user's EMAIL.
 *
 * WHEN IS THIS CALLED?
 *   1. During login: Spring Security calls this to verify the user exists
 *   2. During JWT validation: The JwtAuthenticationFilter calls this
 *      to load the user's details for the current request
 *
 * WHAT IS UserDetails?
 * UserDetails is Spring Security's representation of a user.
 * It contains:
 *   - username (email in our case)
 *   - password (hashed)
 *   - authorities (roles/permissions)
 *   - account status flags (enabled, locked, etc.)
 *
 * We use Spring Security's built-in User class to create UserDetails objects.
 *
 * ============================================================
 */

import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/*
 * @Service: Marks this as a service-layer bean.
 * Spring will create and manage a single instance.
 *
 * @RequiredArgsConstructor: Lombok annotation that generates
 * a constructor with all FINAL fields.
 * This is the recommended way to do dependency injection in Spring:
 *
 *   Instead of:
 *     @Autowired
 *     private UserRepository userRepository;
 *
 *   We use:
 *     private final UserRepository userRepository;
 *     // Lombok generates the constructor automatically
 *
 * WHY? Constructor injection is:
 *   1. Testable (you can pass mocks in tests)
 *   2. Immutable (fields are final)
 *   3. Explicit (all dependencies are visible in the constructor)
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    // Spring automatically injects the UserRepository bean here
    private final UserRepository userRepository;

    /*
     * ========================================
     * LOAD USER BY USERNAME (EMAIL)
     * ========================================
     *
     * This method is called by Spring Security whenever it needs
     * to authenticate a user or validate a JWT token.
     *
     * FLOW:
     *   1. Receives the email (username)
     *   2. Looks up the user in the database
     *   3. If not found → throws UsernameNotFoundException
     *   4. If found → converts our User entity to Spring Security's UserDetails
     *
     * The UserDetails object contains:
     *   - email (as username)
     *   - hashed password
     *   - role (as a GrantedAuthority with "ROLE_" prefix)
     *
     * WHY THE "ROLE_" PREFIX?
     * Spring Security uses a convention: all roles must start with "ROLE_".
     * So "CUSTOMER" becomes "ROLE_CUSTOMER".
     * This prefix is used internally by Spring Security for hasRole() checks.
     *
     * When you write @PreAuthorize("hasRole('CUSTOMER')"),
     * Spring Security actually checks for "ROLE_CUSTOMER" authority.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Look up the user by email in our database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email
                ));

        // Convert our User entity to Spring Security's UserDetails
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),            // username (we use email)
                user.getPassword(),          // hashed password
                user.getActive(),            // enabled (active users can login)
                true,                        // accountNonExpired
                true,                        // credentialsNonExpired
                true,                        // accountNonLocked
                Collections.singletonList(   // authorities (roles)
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                )
        );
    }
}
