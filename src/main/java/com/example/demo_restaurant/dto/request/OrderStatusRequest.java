package com.example.demo_restaurant.dto.request;

import com.example.demo_restaurant.model.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {
}