package com.example.demo_restaurant.dto.response;

import java.math.BigDecimal;

public record DishResponse(Long id, Long categoryId, String name, String ingredients, BigDecimal price, String imageUrl) {
}