package com.quickcommerce.order.repository;

import com.quickcommerce.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    // OrderItems are managed through the Order entity (cascade = ALL)
    // So we rarely need custom queries here.
    // The basic CRUD from JpaRepository is sufficient.
}
