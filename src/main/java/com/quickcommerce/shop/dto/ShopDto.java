package com.quickcommerce.shop.dto;

/*
 * ============================================================
 * ShopDto.java — DTO for Shop Requests/Responses
 * ============================================================
 *
 * Used for both creating shops and returning shop data.
 * The ownerId is set from the JWT token (authenticated user),
 * not from the request body — this prevents users from
 * creating shops on behalf of others.
 *
 * ============================================================
 */

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopDto {

    private Long id;

    @NotBlank(message = "Shop name is required")
    private String shopName;

    @NotBlank(message = "Shop address is required")
    private String shopAddress;

    private String description;
    private Long ownerId;
    private String ownerName;
    private Boolean active;
}
