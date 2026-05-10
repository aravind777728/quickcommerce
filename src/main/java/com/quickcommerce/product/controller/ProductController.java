package com.quickcommerce.product.controller;

import com.quickcommerce.product.dto.ProductDto;
import com.quickcommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** GET /api/products — Browse all available products (PUBLIC) */
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /** GET /api/products/{id} — Get product details (PUBLIC) */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    /** GET /api/products/shop/{shopId} — Products by shop (PUBLIC) */
    @GetMapping("/shop/{shopId}")
    public ResponseEntity<List<ProductDto>> getProductsByShop(@PathVariable Long shopId) {
        return ResponseEntity.ok(productService.getProductsByShop(shopId));
    }

    /** GET /api/products/search?keyword=milk — Search products (PUBLIC) */
    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    /** POST /api/products — Add product (SHOPKEEPER only) */
    @PostMapping
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<ProductDto> addProduct(
            @Valid @RequestBody ProductDto productDto,
            Authentication authentication) {
        ProductDto created = productService.addProduct(productDto, authentication.getName());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /** PUT /api/products/{id} — Update product (SHOPKEEPER only) */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDto productDto,
            Authentication authentication) {
        return ResponseEntity.ok(productService.updateProduct(id, productDto, authentication.getName()));
    }

    /** DELETE /api/products/{id} — Delete product (SHOPKEEPER only) */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SHOPKEEPER')")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id,
            Authentication authentication) {
        productService.deleteProduct(id, authentication.getName());
        return ResponseEntity.ok("Product deleted successfully");
    }
}
