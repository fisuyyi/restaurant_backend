package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Dish;
import com.company.restaurant.backend.model.DishIngredient;
import com.company.restaurant.backend.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DishIngredientRepository extends JpaRepository<DishIngredient, Long> {
    boolean existsByDishAndIngredient(Dish dish, Warehouse ingredient);
}
