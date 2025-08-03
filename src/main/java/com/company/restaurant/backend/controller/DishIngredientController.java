package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Dish.DishIngredientDTO;
import com.company.restaurant.backend.service.DishIngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dish-ingredients")
@RequiredArgsConstructor
public class DishIngredientController {

    private final DishIngredientService dishIngredientService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DishIngredientDTO> create(@Valid @RequestBody DishIngredientDTO dto) {
        return ResponseEntity.ok(dishIngredientService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DishIngredientDTO> update(@PathVariable Long id, @Valid @RequestBody DishIngredientDTO dto) {
        return ResponseEntity.ok(dishIngredientService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dishIngredientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DishIngredientDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(dishIngredientService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<DishIngredientDTO>> getAll() {
        return ResponseEntity.ok(dishIngredientService.getAll());
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Page<DishIngredientDTO>> getPaged(
            @RequestParam(required = false) Long dishId,
            @RequestParam(required = false) Long ingredientId,
            @RequestParam(required = false) Long unitId,
            @RequestParam(required = false) Double quantityMin,
            @RequestParam(required = false) Double quantityMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                dishIngredientService.getPaged(
                        dishId, ingredientId, unitId,
                        quantityMin, quantityMax,
                        page, size, sortBy, direction
                )
        );
    }
}
