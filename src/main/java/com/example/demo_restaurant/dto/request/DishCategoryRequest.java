package com.example.demo_restaurant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record DishCategoryRequest(
        @NotBlank(message = "Der Kategoriename darf nicht leer sein")
        @Size(max = 100, message = "Der Kategoriename darf höchstens 100 Zeichen lang sein")
        String name,
        @Size(max = 2048)
        @Pattern(regexp = "(?i)(?:https?://[^/\\s?#]+[^\\s]*|/api/menu-images/[0-9a-f-]{36}\\.(?:jpg|png|webp)|)",
                message = "Das Bild muss eine HTTP- oder HTTPS-Adresse haben.")
        String imageUrl
) {
}
