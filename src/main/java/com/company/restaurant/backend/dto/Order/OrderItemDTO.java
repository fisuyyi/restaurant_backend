package com.company.restaurant.backend.dto.Order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderItemDTO(
        Long id,

        @NotNull(message = "Заказ обязателен")
        Long orderId,

        @NotNull(message = "Блюдо обязательно")
        Long dishId,

        String dishName,

        @Min(value = 1, message = "Количество должно быть не менее 1")
        int quantity,

        @Min(value = 0, message = "Цена не может быть отрицательной")
        double price
) {}
