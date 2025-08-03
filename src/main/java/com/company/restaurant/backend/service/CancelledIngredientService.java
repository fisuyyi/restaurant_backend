package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.CancelledIngredientDTO;
import com.company.restaurant.backend.dto.CancelledIngredientFilterDTO;
import com.company.restaurant.backend.dto.CancelledIngredientReturnDTO;
import com.company.restaurant.backend.model.Order;
import com.company.restaurant.backend.model.OrderItem;

import java.time.LocalDateTime;
import java.util.List;

public interface CancelledIngredientService {
    void logCancelledIngredients(Order order);
    void logCancelledIngredientsForOrderItem(OrderItem item);
    void logCancelledIngredientsPartial(OrderItem item, int cancelledQuantity);
    List<CancelledIngredientDTO> getAllCancelledIngredients(); // новый
    void deleteAllCancelledIngredients();

    void deleteByOrderId(Long orderId);

    void deleteByDishId(Long dishId);

    void deleteByIngredientId(Long ingredientId);

    void deleteBeforeDate(LocalDateTime before);

    void deleteBetweenDates(LocalDateTime from, LocalDateTime to);

    void returnToWarehouse(List<CancelledIngredientReturnDTO> ingredientsToReturn);

    List<CancelledIngredientDTO> getFiltered(CancelledIngredientFilterDTO filter);

}
