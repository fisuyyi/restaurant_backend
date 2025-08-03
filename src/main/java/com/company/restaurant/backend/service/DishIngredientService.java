package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Dish.DishIngredientDTO;
import com.company.restaurant.backend.model.Dish;
import org.springframework.data.domain.Page;
import com.company.restaurant.backend.model.Order;

import java.util.List;

public interface DishIngredientService {
    DishIngredientDTO create(DishIngredientDTO dto);
    DishIngredientDTO update(Long id, DishIngredientDTO dto);
    void delete(Long id);
    DishIngredientDTO getById(Long id);
    List<DishIngredientDTO> getAll();
    void decreaseWarehouseByDish(Dish dish, int quantity);
    void increaseWarehouseByDish(Dish dish, int quantity);
    Page<DishIngredientDTO> getPaged(Long dishId, Long ingredientId, Long unitId,
                                     Double quantityMin, Double quantityMax,
                                     int page, int size, String sortBy, String direction);
}
