package com.quickcommerce.order.dto;

/*
 * ============================================================
 * PlaceOrderRequest.java — DTO for Placing an Order
 * ============================================================
 *
 * When a customer places an order, they send:
 *   1. The shop ID they're ordering from
 *   2. A list of cart items (product + quantity)
 *   3. Their delivery address
 *
 * The customer ID comes from the JWT token (not the request body)
 * to prevent users from placing orders on behalf of others.
 *
 * ============================================================
 */

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderRequest {

    @NotNull(message = "Shop ID is required")
    private Long shopId;

    /*
     * @NotEmpty: The list cannot be null or empty.
     * @Valid: Validates each CartItemDto inside the list too!
     *   Without @Valid, the @NotNull on productId inside CartItemDto
     *   would NOT be checked.
     */
    @NotEmpty(message = "Cart items cannot be empty")
    @Valid
    private List<CartItemDto> items;

    @NotBlank(message = "Delivery address is required")
    private String deliveryAddress;
}
