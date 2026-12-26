package com.example.demo_restaurant.controller;

import com.example.demo_restaurant.dto.request.OrderAcceptanceRequest;
import com.example.demo_restaurant.dto.request.OrderStatusRequest;
import com.example.demo_restaurant.dto.response.AdminOrderResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.demo_restaurant.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {
    private final OrderService service;

    public AdminOrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminOrderResponse> getOrders() {
        return service.getOrders();
    }

    @PutMapping("/{id}/acceptance")
    public AdminOrderResponse acceptOrder(@PathVariable("id") Long id, @Valid @RequestBody OrderAcceptanceRequest request) {
        return service.acceptOrder(id, request.minutes());
    }

    @PutMapping("/{id}/status")
    public AdminOrderResponse updateStatus(@PathVariable("id") Long id, @Valid @RequestBody OrderStatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}