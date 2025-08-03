package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.CancelledIngredient;
import com.company.restaurant.backend.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface CancelledIngredientRepository extends JpaRepository<CancelledIngredient, Long> {
    List<CancelledIngredient> findByOrder(Order order);
    void deleteByOrderId(Long orderId);

    void deleteByDishId(Long dishId);

    void deleteByIngredientId(Long ingredientId);

    void deleteByCancelledAtBefore(LocalDateTime before);

    void deleteByCancelledAtBetween(LocalDateTime from, LocalDateTime to);
}
