package com.example.demo_restaurant.repository;

import com.example.demo_restaurant.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByDishId(Long dishId);
}
