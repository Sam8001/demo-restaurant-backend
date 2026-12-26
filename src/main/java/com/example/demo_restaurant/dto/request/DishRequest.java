package com.example.demo_restaurant.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DishRequest(
        @NotNull @Positive Long categoryId,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String ingredients,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotNull Boolean available,
        @Size(max = 2048)
        @Pattern(regexp = "(?i)(?:https?://[^/\\s?#]+[^\\s]*|/api/menu-images/[0-9a-f-]{36}\\.(?:jpg|png|webp)|)",
                message = "Das Bild muss eine HTTP- oder HTTPS-Adresse haben.")
        String imageUrl) {
}