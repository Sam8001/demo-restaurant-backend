package com.example.demo_restaurant.dto.response;

import com.example.demo_restaurant.model.enums.OrderStatus;
import com.example.demo_restaurant.model.enums.OrderType;
import com.example.demo_restaurant.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record AdminOrderResponse(Long id, Instant createdAt, OrderStatus status, OrderType orderType,
                                 PaymentMethod paymentMethod, BigDecimal totalPrice, String customerName,
                                 String phone, String email, String notice, Address address, List<Item> items,
                                 Integer estimatedMinutes, Instant expectedReadyAt) {
    public record Address(String street, String houseNo, String postalCode, String city) {}
    public record Item(Long id, String name, int quantity, BigDecimal unitPrice, String notice) {}
}