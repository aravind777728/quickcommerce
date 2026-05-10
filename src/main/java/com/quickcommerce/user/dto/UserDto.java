package com.quickcommerce.user.dto;

/*
 * ============================================================
 * UserDto.java — DTO for User Responses
 * ============================================================
 *
 * Used when returning user data in API responses.
 * Notice: NO password field! We NEVER send passwords to clients.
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
public class UserDto {

    private Long id;
    private String name;
    private String email;
    private String role;
    private Boolean active;
    private String phone;
}
