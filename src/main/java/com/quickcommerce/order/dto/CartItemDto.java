package com.quickcommerce.order.dto;

/*
 * ============================================================
 * CartItemDto.java — DTO for Cart Items
 * ============================================================
 *
 * When a customer places an order, the frontend sends a list
 * of CartItemDto objects. Each one specifies which product
 * and how many units the customer wants.
 *
 * The cart itself is managed on the FRONTEND (in localStorage).
 * When the customer clicks "Place Order", all cart items are
 * sent to the backend as a list of CartItemDto objects.
 *
 * ============================================================
 */

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto {

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
