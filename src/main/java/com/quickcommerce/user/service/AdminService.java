package com.quickcommerce.user.service;

import com.quickcommerce.exception.ResourceNotFoundException;
import com.quickcommerce.order.dto.OrderDto;
import com.quickcommerce.order.dto.OrderItemDto;
import com.quickcommerce.order.repository.OrderRepository;
import com.quickcommerce.shop.dto.ShopDto;
import com.quickcommerce.shop.repository.ShopRepository;
import com.quickcommerce.user.dto.UserDto;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final OrderRepository orderRepository;

    /** Get all users */
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapUserToDto)
                .collect(Collectors.toList());
    }

    /** Get all shops */
    public List<ShopDto> getAllShops() {
        return shopRepository.findAll().stream()
                .map(shop -> ShopDto.builder()
                        .id(shop.getId())
                        .shopName(shop.getShopName())
                        .shopAddress(shop.getShopAddress())
                        .description(shop.getDescription())
                        .ownerId(shop.getOwner().getId())
                        .ownerName(shop.getOwner().getName())
                        .active(shop.getActive())
                        .build())
                .collect(Collectors.toList());
    }

    /** Get all orders */
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> OrderDto.builder()
                        .id(order.getId())
                        .customerId(order.getCustomer().getId())
                        .customerName(order.getCustomer().getName())
                        .shopId(order.getShop().getId())
                        .shopName(order.getShop().getShopName())
                        .totalPrice(order.getTotalPrice())
                        .status(order.getStatus().name())
                        .orderDate(order.getOrderDate())
                        .deliveryAddress(order.getDeliveryAddress())
                        .deliveryPartnerName(order.getDeliveryPartner() != null
                                ? order.getDeliveryPartner().getName() : null)
                        .items(order.getItems().stream()
                                .map(item -> OrderItemDto.builder()
                                        .id(item.getId())
                                        .productId(item.getProduct().getId())
                                        .productName(item.getProduct().getName())
                                        .quantity(item.getQuantity())
                                        .price(item.getPrice())
                                        .build())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
    }

    /** Suspend or activate a user */
    public UserDto toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!user.getActive());
        User saved = userRepository.save(user);
        return mapUserToDto(saved);
    }

    private UserDto mapUserToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .active(user.getActive())
                .phone(user.getPhone())
                .build();
    }
}
