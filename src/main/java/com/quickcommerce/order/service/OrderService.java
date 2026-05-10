package com.quickcommerce.order.service;

import com.quickcommerce.exception.BadRequestException;
import com.quickcommerce.exception.ResourceNotFoundException;
import com.quickcommerce.order.dto.*;
import com.quickcommerce.order.entity.Order;
import com.quickcommerce.order.entity.OrderItem;
import com.quickcommerce.order.entity.OrderStatus;
import com.quickcommerce.order.repository.OrderRepository;
import com.quickcommerce.product.entity.Product;
import com.quickcommerce.product.repository.ProductRepository;
import com.quickcommerce.shop.entity.Shop;
import com.quickcommerce.shop.repository.ShopRepository;
import com.quickcommerce.user.entity.Role;
import com.quickcommerce.user.entity.User;
import com.quickcommerce.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    /**
     * Place a new order.
     * @Transactional: Ensures ALL database operations in this method
     * succeed or fail together. If inventory deduction fails,
     * the order creation is also rolled back.
     */
    @Transactional
    public OrderDto placeOrder(PlaceOrderRequest request, String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Shop shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        // Build order items and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (CartItemDto cartItem : request.getItems()) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + cartItem.getProductId()));

            // Validate product belongs to the specified shop
            if (!product.getShop().getId().equals(shop.getId())) {
                throw new BadRequestException("Product " + product.getName()
                        + " does not belong to shop " + shop.getShopName());
            }

            // Check stock
            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new BadRequestException("Insufficient stock for " + product.getName()
                        + ". Available: " + product.getQuantity());
            }

            // Deduct inventory
            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            // Create order item with price snapshot
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalPrice = totalPrice.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItems.add(orderItem);
        }

        // Build the order
        Order order = Order.builder()
                .customer(customer)
                .shop(shop)
                .totalPrice(totalPrice)
                .status(OrderStatus.PLACED)
                .deliveryAddress(request.getDeliveryAddress())
                .items(new ArrayList<>())
                .build();

        // Set the back-reference on each item
        for (OrderItem item : orderItems) {
            item.setOrder(order);
            order.getItems().add(item);
        }

        Order savedOrder = orderRepository.save(order);
        return mapToDto(savedOrder);
    }

    /** Get orders for the authenticated customer */
    public List<OrderDto> getMyOrders(String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customer.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    /** Get orders for the shopkeeper's shop */
    public List<OrderDto> getShopOrders(String shopkeeperEmail) {
        User shopkeeper = userRepository.findByEmail(shopkeeperEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Shop shop = shopRepository.findByOwnerId(shopkeeper.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));
        return orderRepository.findByShopIdOrderByOrderDateDesc(shop.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    /** Accept an order (shopkeeper) */
    @Transactional
    public OrderDto acceptOrder(Long orderId, String shopkeeperEmail) {
        Order order = getOrderForShopkeeper(orderId, shopkeeperEmail);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Can only accept orders with PLACED status");
        }

        order.setStatus(OrderStatus.ACCEPTED);

        // Auto-assign a delivery partner (pick first available one)
        List<User> partners = userRepository.findByRole(Role.DELIVERY_PARTNER);
        if (!partners.isEmpty()) {
            order.setDeliveryPartner(partners.get(0));
        }

        return mapToDto(orderRepository.save(order));
    }

    /** Reject an order (shopkeeper) */
    @Transactional
    public OrderDto rejectOrder(Long orderId, String shopkeeperEmail) {
        Order order = getOrderForShopkeeper(orderId, shopkeeperEmail);

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Can only reject orders with PLACED status");
        }

        // Restore inventory
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.REJECTED);
        return mapToDto(orderRepository.save(order));
    }

    /** Get all orders (admin) */
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToDto).collect(Collectors.toList());
    }

    private Order getOrderForShopkeeper(Long orderId, String email) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        User shopkeeper = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Shop shop = shopRepository.findByOwnerId(shopkeeper.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found"));

        if (!order.getShop().getId().equals(shop.getId())) {
            throw new BadRequestException("This order doesn't belong to your shop");
        }
        return order;
    }

    private OrderDto mapToDto(Order order) {
        List<OrderItemDto> items = order.getItems().stream()
                .map(item -> OrderItemDto.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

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
                .items(items)
                .build();
    }
}
