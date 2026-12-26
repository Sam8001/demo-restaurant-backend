package com.example.demo_restaurant.mapper;

import com.example.demo_restaurant.dto.response.AdminDishResponse;
import com.example.demo_restaurant.dto.response.DishResponse;
import com.example.demo_restaurant.model.Dish;

public final class DishMapper {

    public static AdminDishResponse toAdminResponse(Dish dish) {
        return new AdminDishResponse(dish.getId(),
                dish.getCategory().getId(), dish.getName(), dish.getIngredients(), dish.getPrice(), dish.isAvailable(), dish.getImageUrl());
    }

    private DishMapper() {
    }

    public static DishResponse toResponse(Dish dish) {
        return new DishResponse(dish.getId(), dish.getCategory().getId(),
                dish.getName(), dish.getIngredients(), dish.getPrice(), dish.getImageUrl());
    }
}