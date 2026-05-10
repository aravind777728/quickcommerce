package com.quickcommerce.delivery.controller;

import com.quickcommerce.delivery.service.DeliveryService;
import com.quickcommerce.order.dto.OrderDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    /** GET /api/delivery/assigned — My assigned deliveries */
    @GetMapping("/assigned")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<List<OrderDto>> getAssignedDeliveries(Authentication auth) {
        return ResponseEntity.ok(deliveryService.getAssignedDeliveries(auth.getName()));
    }

    /** PUT /api/delivery/{id}/pickup — Mark as picked up */
    @PutMapping("/{id}/pickup")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<OrderDto> markPickedUp(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(deliveryService.markPickedUp(id, auth.getName()));
    }

    /** PUT /api/delivery/{id}/deliver — Mark as delivered */
    @PutMapping("/{id}/deliver")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<OrderDto> markDelivered(
            @PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(deliveryService.markDelivered(id, auth.getName()));
    }
}
