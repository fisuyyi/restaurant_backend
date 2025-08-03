package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Dish.DishDTO;
import com.company.restaurant.backend.repository.DishRepository;
import com.company.restaurant.backend.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;
    private final DishRepository dishRepository;

    // 📌 Создание блюда
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DishDTO> createDish(@RequestBody DishDTO dishDTO) {
        return ResponseEntity.ok(dishService.createDish(dishDTO));
    }

    // 📌 Получение всех блюд
    @GetMapping
    public ResponseEntity<List<DishDTO>> getAllDishes() {
        return ResponseEntity.ok(dishService.getAllDishes());
    }

    // 📌 Получение блюда по ID
    @GetMapping("/{id}")
    public ResponseEntity<DishDTO> getDishById(@PathVariable Long id) {
        return dishService.getDishById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<DishDTO>> getDishesPaged(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                dishService.getDishesPaged(categoryId, available, page, size, sortBy, direction)
        );
    }



    // 📌 Фильтрация блюд по категории
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<DishDTO>> getDishesByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(dishService.getDishesByCategory(categoryId));
    }

    // 📌 Фильтрация блюд по наличию
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('WAITER', 'MANAGER', 'ADMIN')")
    public ResponseEntity<List<DishDTO>> getAvailableDishes() {
        return ResponseEntity.ok(dishService.getDishesByAvailability(true));
    }


    // 📌 Обновление блюда
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DishDTO> updateDish(@PathVariable Long id, @RequestBody DishDTO dishDTO) {
        return ResponseEntity.ok(dishService.updateDish(id, dishDTO));
    }

    // 📌 Удаление блюда (с удалением фото)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDish(@PathVariable Long id) {
        dishService.deleteDish(id);
        return ResponseEntity.noContent().build();
    }

    // 📌 Загрузка фото для блюда
    @PostMapping(value = "/{id}/photo", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> uploadDishPhoto(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(dishService.uploadDishPhoto(id, file));
    }

    @GetMapping("/dish-options")
    public ResponseEntity<List<DishShortDTO>> getDishOptions() {
        return ResponseEntity.ok(
                dishRepository.findAll().stream()
                        .map(d -> new DishShortDTO(d.getId(), d.getName()))
                        .toList()
        );
    }

    public record DishShortDTO(Long id, String name) {}

}
