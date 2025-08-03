package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByCategoryId(Long categoryId);
    List<Dish> findByAvailable(boolean available);
    List<Dish> findByAvailableTrue();
    Optional<Dish> findByNameAndCategoryId(String name, Long categoryId);

    @Query("SELECT d FROM Dish d " +
            "WHERE (:categoryId IS NULL OR d.category.id = :categoryId) " +
            "AND (:available IS NULL OR d.available = :available)")
    Page<Dish> findFilteredDishes(
            @Param("categoryId") Long categoryId,
            @Param("available") Boolean available,
            Pageable pageable
    );

    @Query("SELECT d FROM Dish d LEFT JOIN FETCH d.ingredients WHERE d.id = :id")
    Optional<Dish> findByIdWithIngredients(@Param("id") Long id);


    long countByAvailableFalse();


}
