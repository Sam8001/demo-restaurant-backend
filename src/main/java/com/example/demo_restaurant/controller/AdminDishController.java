package com.example.demo_restaurant.controller;

import com.example.demo_restaurant.dto.request.DishRequest;
import com.example.demo_restaurant.dto.response.AdminDishResponse;
import com.example.demo_restaurant.service.DishService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dishes")
public class AdminDishController {
    private final DishService service;

    public AdminDishController(DishService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminDishResponse> getDishes() {
        return service.getDishes();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminDishResponse createDish(@Valid @RequestBody DishRequest request) {
        return service.createDish(request);
    }

    @PutMapping("/{id}")
    public AdminDishResponse updateDish(@PathVariable("id") Long id, @Valid @RequestBody DishRequest request) {
        return service.updateDish(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDish(@PathVariable("id") Long id) {
        service.deleteDish(id);
    }
}