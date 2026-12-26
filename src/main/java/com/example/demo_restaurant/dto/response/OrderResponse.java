package com.example.demo_restaurant.dto.response;

import com.example.demo_restaurant.model.enums.OrderStatus;
import com.example.demo_restaurant.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(Long id, OrderStatus status, PaymentMethod paymentMethod, BigDecimal totalPrice, UUID trackingToken) {}