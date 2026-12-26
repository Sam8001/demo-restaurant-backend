package com.example.demo_restaurant.mapper;

import com.example.demo_restaurant.dto.response.AdminOrderResponse;
import com.example.demo_restaurant.model.Order;
import com.example.demo_restaurant.model.enums.OrderType;

public final class AdminOrderMapper {
    private AdminOrderMapper() {}

    public static AdminOrderResponse toResponse(Order order) {
        var address = order.getOrderType() == OrderType.DELIVERY
                ? new AdminOrderResponse.Address(order.getDeliveryStreet(), order.getDeliveryHouseNo(),
                        order.getDeliveryPostalCode(), order.getDeliveryCity())
                : null;
        var items = order.getItems().stream()
                .map(item -> new AdminOrderResponse.Item(item.getId(), item.getDish().getName(),
                        item.getQuantity(), item.getUnitPrice(), item.getNotice()))
                .toList();
        return new AdminOrderResponse(order.getId(), order.getCreatedAt(), order.getStatus(), order.getOrderType(),
                order.getPaymentMethod(), order.getTotalPrice(), order.getCustomer().getName(),
                order.getCustomer().getTelNo(), order.getContactEmail(), order.getNotice(), address, items,
                order.getEstimatedMinutes(), order.getExpectedReadyAt());
    }
}