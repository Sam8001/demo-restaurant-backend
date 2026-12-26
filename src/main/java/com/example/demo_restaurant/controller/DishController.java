package com.example.demo_restaurant.controller;

import com.example.demo_restaurant.dto.response.DishResponse;
import com.example.demo_restaurant.service.DishService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService service;

    public DishController(DishService service) {
        this.service = service;
    }

    @GetMapping
    public List<DishResponse> getAllDishes() {
        return service.getAvailableDishes();
    }
}