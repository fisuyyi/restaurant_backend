package com.company.restaurant.backend.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CancelledIngredientDTO {
    private Long id;
    private Long orderId;
    private Long dishId;
    private String dishName;
    private Long ingredientId;
    private String ingredientName;
    private double quantity;
    private int dishCount;
    private LocalDateTime cancelledAt;
}

