package com.company.restaurant.backend.dto.Dish;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDTO(
        Long id,

        @NotBlank(message = "Название категории обязательно")
        @Size(max = 100, message = "Название категории не может быть длиннее 100 символов")
        String name
) {}
