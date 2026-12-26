package com.example.demo_restaurant.mapper;

import com.example.demo_restaurant.dto.request.DishCategoryRequest;
import com.example.demo_restaurant.dto.response.DishCategoryResponse;
import com.example.demo_restaurant.model.DishCategory;

public final class DishCategoryMapper {

    private DishCategoryMapper() {
    }

    public static DishCategory toEntity(DishCategoryRequest request) {
        return new DishCategory(request.name());
    }

    public static DishCategoryResponse toResponse(DishCategory category) {
        return new DishCategoryResponse(category.getId(), category.getName(), category.getImageUrl());
    }
}
