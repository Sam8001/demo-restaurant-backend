package com.example.demo_restaurant.dto.response;

import com.example.demo_restaurant.model.Order;
import com.example.demo_restaurant.model.enums.OrderStatus;

import java.time.Instant;

public record OrderLiveStatus(Long id, OrderStatus status, Integer estimatedMinutes, Instant expectedReadyAt) {
    public static OrderLiveStatus from(Order order) {
        return new OrderLiveStatus(order.getId(), order.getStatus(), order.getEstimatedMinutes(), order.getExpectedReadyAt());
    }
}