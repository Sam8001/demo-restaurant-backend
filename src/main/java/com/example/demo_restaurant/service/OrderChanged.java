package com.example.demo_restaurant.service;

import com.example.demo_restaurant.dto.response.AdminOrderResponse;
import com.example.demo_restaurant.dto.response.OrderLiveStatus;

public record OrderChanged(AdminOrderResponse order, OrderLiveStatus status, boolean created) {
}