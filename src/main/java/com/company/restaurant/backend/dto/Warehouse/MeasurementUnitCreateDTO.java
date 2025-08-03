package com.company.restaurant.backend.dto.Warehouse;

import jakarta.validation.constraints.NotBlank;

public record MeasurementUnitCreateDTO(
        @NotBlank(message = "Название единицы измерения обязательно")
        String name
) {}

