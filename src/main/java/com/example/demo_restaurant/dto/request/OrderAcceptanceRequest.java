package com.example.demo_restaurant.dto.request;

import jakarta.validation.constraints.NotNull;

public record OrderAcceptanceRequest(@NotNull Integer minutes) {
}