package com.company.restaurant.backend.dto.Dish;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;


public record DishDTO(
        Long id,

        @NotBlank(message = "Название блюда обязательно")
        @Size(max = 100, message = "Название блюда не может быть длиннее 100 символов")
        String name,

        @Size(max = 255, message = "Описание не может быть длиннее 255 символов")
        String description,

        Long categoryId,

        @Min(value = 0, message = "Цена не может быть отрицательной")
        double price,

        String photo,

        boolean available,
        Double averageRating

) {}
