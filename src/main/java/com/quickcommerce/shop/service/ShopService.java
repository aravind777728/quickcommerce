package com.quickcommerce.shop.service;

import com.quickcommerce.exception.BadRequestException;
import com.quickcommerce.exception.ResourceNotFoundException;
import com.quickcommerce.shop.dto.ShopDto;
import com.quickcommerce.shop.entity.Shop;
import com.quickcommerce.shop.repository.ShopRepository;
import com.quickcommerce.user.entity.Role;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    /**
     * Create a new shop for the authenticated shopkeeper.
     * Business rules:
     *   - Only users with SHOPKEEPER role can create shops
     *   - Each shopkeeper can only have ONE shop
     */
    public ShopDto createShop(ShopDto shopDto, String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (owner.getRole() != Role.SHOPKEEPER) {
            throw new BadRequestException("Only shopkeepers can create shops");
        }

        if (shopRepository.existsByOwnerId(owner.getId())) {
            throw new BadRequestException("You already have a shop. Each shopkeeper can have only one shop.");
        }

        Shop shop = Shop.builder()
                .shopName(shopDto.getShopName())
                .shopAddress(shopDto.getShopAddress())
                .description(shopDto.getDescription())
                .owner(owner)
                .active(true)
                .build();

        Shop savedShop = shopRepository.save(shop);
        return mapToDto(savedShop);
    }

    /** Get all active shops (for customer browsing) */
    public List<ShopDto> getAllActiveShops() {
        return shopRepository.findByActive(true).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /** Get all shops (for admin) */
    public List<ShopDto> getAllShops() {
        return shopRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /** Get a specific shop by ID */
    public ShopDto getShopById(Long id) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + id));
        return mapToDto(shop);
    }

    /** Get the shop owned by the authenticated user */
    public ShopDto getMyShop(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Shop shop = shopRepository.findByOwnerId(owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("You haven't created a shop yet"));
        return mapToDto(shop);
    }

    /** Update shop details */
    public ShopDto updateShop(Long id, ShopDto shopDto, String ownerEmail) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        if (!shop.getOwner().getEmail().equals(ownerEmail)) {
            throw new BadRequestException("You can only update your own shop");
        }

        shop.setShopName(shopDto.getShopName());
        shop.setShopAddress(shopDto.getShopAddress());
        shop.setDescription(shopDto.getDescription());

        Shop updatedShop = shopRepository.save(shop);
        return mapToDto(updatedShop);
    }

    /** Convert Shop entity to ShopDto */
    private ShopDto mapToDto(Shop shop) {
        return ShopDto.builder()
                .id(shop.getId())
                .shopName(shop.getShopName())
                .shopAddress(shop.getShopAddress())
                .description(shop.getDescription())
                .ownerId(shop.getOwner().getId())
                .ownerName(shop.getOwner().getName())
                .active(shop.getActive())
                .build();
    }
}
