package com.example.demo_restaurant.dto.request;

import com.example.demo_restaurant.model.enums.OrderType;
import com.example.demo_restaurant.model.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record OrderRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Pattern(regexp = "[0-9+()/ .-]{3,30}") String phone,
        @Email @Size(max = 254) String email,
        @NotNull OrderType orderType,
        @NotNull PaymentMethod paymentMethod,
        @Valid Address address,
        @Size(max = 500) String notice,
        @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> items) {

    public record Address(
            @NotBlank @Size(max = 150) String street,
            @NotBlank @Size(max = 10) String houseNo,
            @NotBlank @Size(max = 10) String postalCode,
            @NotBlank @Size(max = 100) String city) {}

    public record Item(
            @NotNull @Positive Long dishId,
            @NotNull @Min(1) @Max(99) Integer quantity,
            @Size(max = 500) String notice) {}
}