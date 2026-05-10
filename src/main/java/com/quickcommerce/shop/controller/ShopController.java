package com.quickcommerce.shop.controller;

import com.quickcommerce.shop.dto.ShopDto;
import com.quickcommerce.shop.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * ShopController — REST API for Shop Operations
 *
 * @PreAuthorize: Method-level security annotation.
 *   Checks the user's role BEFORE the method executes.
 *   If the user doesn't have the required role, Spring returns 403 Forbidden.
 *
 * Authentication parameter: Spring Security automatically injects
 *   the current user's authentication details. We use getName()
 *   to get the email (which we set as the subject in the JWT).
 */
@RestController
@RequestMapping("/api/shops")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    /** GET /api/shops — Browse all active shops (PUBLIC) */
    @GetMapping
    public ResponseEntity<List<ShopDto>> getAllShops() {
        return ResponseEntity.ok(shopService.getAllActiveShops());
    }

    /** GET /api/shops/{id} — Get shop details (PUBLIC) */
    @GetMapping("/{id}")
    public ResponseEntity<ShopDto> getShopById(@PathVariable Long id) {
        return ResponseEntity.ok(shopService.getShopById(id));
    }

    /** GET /api/shops/my — Get my shop (SHOPKEEPER only) */
    @GetMapping("/my")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<ShopDto> getMyShop(Authentication authentication) {
        return ResponseEntity.ok(shopService.getMyShop(authentication.getName()));
    }

    /** POST /api/shops — Create a new shop (SHOPKEEPER only) */
    @PostMapping
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<ShopDto> createShop(
            @Valid @RequestBody ShopDto shopDto,
            Authentication authentication) {
        ShopDto created = shopService.createShop(shopDto, authentication.getName());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /** PUT /api/shops/{id} — Update shop (SHOPKEEPER only) */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<ShopDto> updateShop(
            @PathVariable Long id,
            @Valid @RequestBody ShopDto shopDto,
            Authentication authentication) {
        return ResponseEntity.ok(shopService.updateShop(id, shopDto, authentication.getName()));
    }
}
