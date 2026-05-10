package com.quickcommerce.delivery.service;

import com.quickcommerce.exception.BadRequestException;
import com.quickcommerce.exception.ResourceNotFoundException;
import com.quickcommerce.order.dto.OrderDto;
import com.quickcommerce.order.dto.OrderItemDto;
import com.quickcommerce.order.entity.Order;
import com.quickcommerce.order.entity.OrderStatus;
import com.quickcommerce.order.repository.OrderRepository;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    /** Get orders assigned to the delivery partner */
    public List<OrderDto> getAssignedDeliveries(String partnerEmail) {
        User partner = userRepository.findByEmail(partnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByDeliveryPartnerId(partner.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    /** Mark order as picked up from shop */
    public OrderDto markPickedUp(Long orderId, String partnerEmail) {
        Order order = getOrderForPartner(orderId, partnerEmail);
        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new BadRequestException("Can only pick up ACCEPTED orders");
        }
        order.setStatus(OrderStatus.PICKED_UP);
        return mapToDto(orderRepository.save(order));
    }

    /** Mark order as delivered to customer */
    public OrderDto markDelivered(Long orderId, String partnerEmail) {
        Order order = getOrderForPartner(orderId, partnerEmail);
        if (order.getStatus() != OrderStatus.PICKED_UP) {
            throw new BadRequestException("Can only deliver PICKED_UP orders");
        }
        order.setStatus(OrderStatus.DELIVERED);
        return mapToDto(orderRepository.save(order));
    }

    private Order getOrderForPartner(Long orderId, String email) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        User partner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (order.getDeliveryPartner() == null ||
                !order.getDeliveryPartner().getId().equals(partner.getId())) {
            throw new BadRequestException("This order is not assigned to you");
        }
        return order;
    }

    private OrderDto mapToDto(Order order) {
        return OrderDto.builder()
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
                .build();
    }
}
