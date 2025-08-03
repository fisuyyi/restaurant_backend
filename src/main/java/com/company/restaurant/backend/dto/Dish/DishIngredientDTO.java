package com.company.restaurant.backend.dto.Dish;

import lombok.Data;

@Data
public class DishIngredientDTO {
    private Long id;
    private Long dishId;
    private Long ingredientId;
    private double quantity;
    private Long unitId;
}
