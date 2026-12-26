package com.example.demo_restaurant.dto.response;

import java.math.BigDecimal;

public record AdminDishResponse(Long id, Long categoryId, String name, String ingredients,
                                BigDecimal price, boolean available, String imageUrl) {
}