package com.quickcommerce.order.controller;

import com.quickcommerce.order.dto.OrderDto;
import com.quickcommerce.order.dto.PlaceOrderRequest;
import com.quickcommerce.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** POST /api/orders — Place a new order (CUSTOMER only) */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderDto> placeOrder(
            @Valid @RequestBody PlaceOrderRequest request,
            Authentication authentication) {
        OrderDto order = orderService.placeOrder(request, authentication.getName());
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    /** GET /api/orders/my — Get my orders (CUSTOMER only) */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<OrderDto>> getMyOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getMyOrders(authentication.getName()));
    }

    /** GET /api/orders/shop — Get orders for my shop (SHOPKEEPER only) */
    @GetMapping("/shop")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<List<OrderDto>> getShopOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getShopOrders(authentication.getName()));
    }

    /** PUT /api/orders/{id}/accept — Accept an order (SHOPKEEPER only) */
    @PutMapping("/{id}/accept")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<OrderDto> acceptOrder(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(orderService.acceptOrder(id, authentication.getName()));
    }

    /** PUT /api/orders/{id}/reject — Reject an order (SHOPKEEPER only) */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<OrderDto> rejectOrder(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(orderService.rejectOrder(id, authentication.getName()));
    }
}
