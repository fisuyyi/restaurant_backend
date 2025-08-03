package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.CancelledIngredientDTO;
import com.company.restaurant.backend.dto.CancelledIngredientFilterDTO;
import com.company.restaurant.backend.dto.CancelledIngredientReturnDTO;
import com.company.restaurant.backend.service.CancelledIngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/cancelled-ingredients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // только для админа
public class CancelledIngredientController {

    private final CancelledIngredientService cancelledIngredientService;

    @GetMapping
    public ResponseEntity<List<CancelledIngredientDTO>> getAll() {
        return ResponseEntity.ok(cancelledIngredientService.getAllCancelledIngredients());
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAll() {
        cancelledIngredientService.deleteAllCancelledIngredients();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-order/{orderId}")
    public ResponseEntity<Void> deleteByOrder(@PathVariable Long orderId) {
        cancelledIngredientService.deleteByOrderId(orderId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-dish/{dishId}")
    public ResponseEntity<Void> deleteByDish(@PathVariable Long dishId) {
        cancelledIngredientService.deleteByDishId(dishId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-ingredient/{ingredientId}")
    public ResponseEntity<Void> deleteByIngredient(@PathVariable Long ingredientId) {
        cancelledIngredientService.deleteByIngredientId(ingredientId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/before-date")
    public ResponseEntity<Void> deleteBeforeDate(@RequestParam("before") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime before) {
        cancelledIngredientService.deleteBeforeDate(before);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/between-dates")
    public ResponseEntity<Void> deleteBetweenDates(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        cancelledIngredientService.deleteBetweenDates(from, to);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/return")
    public ResponseEntity<Void> returnToWarehouse(@RequestBody List<CancelledIngredientReturnDTO> items) {
        cancelledIngredientService.returnToWarehouse(items);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/filtered")
    public ResponseEntity<List<CancelledIngredientDTO>> getFiltered(@RequestBody CancelledIngredientFilterDTO filter) {
        return ResponseEntity.ok(cancelledIngredientService.getFiltered(filter));
    }




}
