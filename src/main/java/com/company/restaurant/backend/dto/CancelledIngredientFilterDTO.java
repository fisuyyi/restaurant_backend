package com.company.restaurant.backend.dto;

import lombok.Data;

@Data
public class CancelledIngredientFilterDTO {
    private Long orderId;
    private Long dishId;
    private String sortBy; // quantity
    private String direction; // asc / desc
}
