package com.example.demo_restaurant.controller;

import com.example.demo_restaurant.dto.request.DishCategoryRequest;
import com.example.demo_restaurant.dto.response.DishCategoryResponse;
import com.example.demo_restaurant.service.DishCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class DishCategoryController {

    private final DishCategoryService service;

    public DishCategoryController(DishCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<DishCategoryResponse> getAllCategories() {
        return service.getAllCategories();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishCategoryResponse createCategory(
            @Valid @RequestBody DishCategoryRequest request) {
        return service.createCategory(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DishCategoryResponse getCategoryById(
            @PathVariable("id") Long id) {
        return service.getCategoryById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DishCategoryResponse updateCategoryById(
            @PathVariable("id") Long id,
            @Valid @RequestBody DishCategoryRequest request) {
        return service.updateCategory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategoryById(
            @PathVariable("id") Long id){
        service.deleteCategoryById(id);
    }
}
