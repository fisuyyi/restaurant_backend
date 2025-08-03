package com.company.restaurant.backend.dto;

public record CancelledIngredientReturnDTO(
        Long cancelledIngredientId,
        int dishCountToReturn
) {}

