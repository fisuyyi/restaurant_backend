package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Dish.DishDTO;
import com.company.restaurant.backend.model.Dish;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Optional;

public interface DishService {
    DishDTO createDish(DishDTO dishDTO);
    List<DishDTO> getAllDishes();
    Optional<DishDTO> getDishById(Long id);
    List<DishDTO> getDishesByCategory(Long categoryId);
    List<DishDTO> getDishesByAvailability(boolean available);
    DishDTO updateDish(Long id, DishDTO dishDTO);
    void deleteDish(Long id);
    String uploadDishPhoto(Long dishId, MultipartFile file);
    boolean isDishAvailable(Dish dish, int quantity);


    Page<DishDTO> getDishesPaged(Long categoryId, Boolean available, int page, int size, String sortBy, String direction);


}
