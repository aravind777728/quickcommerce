package com.quickcommerce.order.dto;

/*
 * ============================================================
 * OrderDto.java — DTO for Order Responses
 * ============================================================
 *
 * Returned when a customer views their orders.
 * Includes order details and a list of items.
 *
 * ============================================================
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long shopId;
    private String shopName;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime orderDate;
    private String deliveryAddress;
    private String deliveryPartnerName;
    private List<OrderItemDto> items;
}
