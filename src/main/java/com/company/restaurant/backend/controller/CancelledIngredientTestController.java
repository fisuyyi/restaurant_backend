package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.model.CancelledIngredient;
import com.company.restaurant.backend.model.Dish;
import com.company.restaurant.backend.model.Order;
import com.company.restaurant.backend.model.Warehouse;
import com.company.restaurant.backend.repository.CancelledIngredientRepository;
import com.company.restaurant.backend.repository.DishRepository;
import com.company.restaurant.backend.repository.OrderRepository;
import com.company.restaurant.backend.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class CancelledIngredientTestController {

    private final CancelledIngredientRepository cancelledIngredientRepository;
    private final DishRepository dishRepository;
    private final OrderRepository orderRepository;
    private final WarehouseRepository warehouseRepository;

    @PostMapping("/cancelled")
    public ResponseEntity<String> createTestCancelledIngredient() {
        // ⚠️ ID-шники замени на реальные существующие значения в твоей базе!
        Long dishId = 1L;
        Long orderId = 18L;
        Long ingredientId = 1L;

        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new RuntimeException("Dish not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Warehouse ingredient = warehouseRepository.findById(ingredientId)
                .orElseThrow(() -> new RuntimeException("Ingredient not found"));

        CancelledIngredient cancelled = new CancelledIngredient();
        cancelled.setDish(dish);
        cancelled.setOrder(order);
        cancelled.setIngredient(ingredient);
        cancelled.setQuantity(150.0);
        cancelled.setCancelledAt(LocalDateTime.now());

        cancelledIngredientRepository.save(cancelled);
        cancelledIngredientRepository.flush(); // 👈 важно

        return ResponseEntity.ok("✅ Запись успешно добавлена в cancelled_ingredient!");
    }
}

