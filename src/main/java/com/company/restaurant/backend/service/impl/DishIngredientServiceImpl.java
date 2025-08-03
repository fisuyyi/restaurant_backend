package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Dish.DishIngredientDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.*;
import com.company.restaurant.backend.service.DishIngredientService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DishIngredientServiceImpl implements DishIngredientService {

    private final DishIngredientRepository dishIngredientRepository;
    private final DishRepository dishRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional
    public DishIngredientDTO create(DishIngredientDTO dto) {
        Dish dish = dishRepository.findById(dto.getDishId())
                .orElseThrow(() -> new ResourceNotFoundException("Блюдо не найдено"));

        Warehouse ingredient = warehouseRepository.findById(dto.getIngredientId())
                .orElseThrow(() -> new ResourceNotFoundException("Ингредиент не найден в складе"));

        boolean exists = dishIngredientRepository.existsByDishAndIngredient(dish, ingredient);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот ингредиент уже добавлен в блюдо");
        }

        DishIngredient entity = new DishIngredient();
        entity.setDish(dish);
        entity.setIngredient(ingredient);
        entity.setUnit(ingredient.getUnit());
        entity.setQuantity(dto.getQuantity());

        return toDto(dishIngredientRepository.save(entity));
    }

    @Override
    @Transactional
    public DishIngredientDTO update(Long id, DishIngredientDTO dto) {
        DishIngredient entity = dishIngredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ингредиент не найден"));

        Dish dish = dishRepository.findById(dto.getDishId())
                .orElseThrow(() -> new ResourceNotFoundException("Блюдо не найдено"));

        Warehouse ingredient = warehouseRepository.findById(dto.getIngredientId())
                .orElseThrow(() -> new ResourceNotFoundException("Ингредиент не найден в складе"));

        boolean duplicateExists = dishIngredientRepository.existsByDishAndIngredient(dish, ingredient)
                && !entity.getId().equals(id);
        if (duplicateExists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Этот ингредиент уже добавлен в блюдо");
        }

        entity.setDish(dish);
        entity.setIngredient(ingredient);
        entity.setUnit(ingredient.getUnit()); // unit обновляется с учетом ингредиента
        entity.setQuantity(dto.getQuantity());

        return toDto(dishIngredientRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        DishIngredient entity = dishIngredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ингредиент не найден"));
        dishIngredientRepository.delete(entity);
    }

    @Override
    public DishIngredientDTO getById(Long id) {
        return dishIngredientRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Ингредиент не найден"));
    }

    @Override
    public List<DishIngredientDTO> getAll() {
        return dishIngredientRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<DishIngredientDTO> getPaged(Long dishId, Long ingredientId, Long unitId,
                                            Double quantityMin, Double quantityMax,
                                            int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        List<DishIngredientDTO> filtered = dishIngredientRepository.findAll().stream()
                .filter(di -> dishId == null || di.getDish().getId().equals(dishId))
                .filter(di -> ingredientId == null || di.getIngredient().getId().equals(ingredientId))
                .filter(di -> unitId == null || di.getUnit().getId().equals(unitId))
                .filter(di -> quantityMin == null || di.getQuantity() >= quantityMin)
                .filter(di -> quantityMax == null || di.getQuantity() <= quantityMax)
                .map(this::toDto)
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<DishIngredientDTO> content = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
    }


    @Override
    @Transactional
    public void decreaseWarehouseByDish(Dish dish, int quantity) {
        List<DishIngredient> ingredients = dish.getIngredients();

        if (ingredients == null || ingredients.isEmpty()) {
            System.out.println("⚠️ Блюдо '" + dish.getName() + "' не содержит ингредиентов — списание пропущено");
            return;
        }

        for (DishIngredient dishIngredient : ingredients) {
            double required = dishIngredient.getQuantity() * quantity;
            Warehouse ingredient = dishIngredient.getIngredient();

            if (ingredient.getQuantity() < required) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недостаточно ингредиента: " + ingredient.getName());
            }

            ingredient.setQuantity(ingredient.getQuantity() - required);
            ingredient.setLastUpdated(LocalDateTime.now());
            warehouseRepository.save(ingredient);

            System.out.printf("📉 Списано %.2f %s из склада (%s)%n",
                    required,
                    dishIngredient.getUnit().getName(),
                    ingredient.getName()
            );
        }
    }

    @Override
    @Transactional
    public void increaseWarehouseByDish(Dish dish, int quantity) {
        List<DishIngredient> ingredients = dish.getIngredients();

        if (ingredients == null || ingredients.isEmpty()) {
            System.out.println("⚠️ Блюдо '" + dish.getName() + "' не содержит ингредиентов — возврат пропущен");
            return;
        }

        for (DishIngredient dishIngredient : ingredients) {
            double toReturn = dishIngredient.getQuantity() * quantity;
            Warehouse ingredient = dishIngredient.getIngredient();

            ingredient.setQuantity(ingredient.getQuantity() + toReturn);
            ingredient.setLastUpdated(LocalDateTime.now());
            warehouseRepository.save(ingredient);

            System.out.printf("📦 Возвращено %.2f %s на склад (%s)%n",
                    toReturn,
                    dishIngredient.getUnit().getName(),
                    ingredient.getName()
            );
        }
    }




    private DishIngredientDTO toDto(DishIngredient entity) {
        DishIngredientDTO dto = new DishIngredientDTO();
        dto.setId(entity.getId());
        dto.setDishId(entity.getDish().getId());
        dto.setIngredientId(entity.getIngredient().getId());
        dto.setUnitId(entity.getUnit().getId()); // unitId только для вывода
        dto.setQuantity(entity.getQuantity());
        return dto;
    }
}