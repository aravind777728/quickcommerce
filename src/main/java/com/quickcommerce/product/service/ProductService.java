package com.quickcommerce.product.service;

import com.quickcommerce.exception.BadRequestException;
import com.quickcommerce.exception.ResourceNotFoundException;
import com.quickcommerce.product.dto.ProductDto;
import com.quickcommerce.product.entity.Product;
import com.quickcommerce.product.repository.ProductRepository;
import com.quickcommerce.shop.entity.Shop;
import com.quickcommerce.shop.repository.ShopRepository;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    /** Add a product to the shopkeeper's shop */
    public ProductDto addProduct(ProductDto dto, String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Shop shop = shopRepository.findByOwnerId(owner.getId())
                .orElseThrow(() -> new BadRequestException("Create a shop first before adding products"));

        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .shop(shop)
                .imageUrl(dto.getImageUrl())
                .available(true)
                .build();

        Product saved = productRepository.save(product);
        return mapToDto(saved);
    }

    /** Get all products (for browsing) */
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getAvailable() && p.getQuantity() > 0)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /** Get products by shop ID */
    public List<ProductDto> getProductsByShop(Long shopId) {
        return productRepository.findByShopIdAndAvailable(shopId, true).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /** Get product by ID */
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToDto(product);
    }

    /** Search products by name */
    public List<ProductDto> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword).stream()
                .filter(Product::getAvailable)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /** Update a product (only by the shop owner) */
    public ProductDto updateProduct(Long id, ProductDto dto, String ownerEmail) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!product.getShop().getOwner().getEmail().equals(ownerEmail)) {
            throw new BadRequestException("You can only update products in your own shop");
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
        product.setImageUrl(dto.getImageUrl());
        if (dto.getAvailable() != null) {
            product.setAvailable(dto.getAvailable());
        }

        Product updated = productRepository.save(product);
        return mapToDto(updated);
    }

    /** Delete a product (only by the shop owner) */
    public void deleteProduct(Long id, String ownerEmail) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!product.getShop().getOwner().getEmail().equals(ownerEmail)) {
            throw new BadRequestException("You can only delete products in your own shop");
        }

        productRepository.delete(product);
    }

    private ProductDto mapToDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .shopId(product.getShop().getId())
                .shopName(product.getShop().getShopName())
                .imageUrl(product.getImageUrl())
                .available(product.getAvailable())
                .build();
    }
}
