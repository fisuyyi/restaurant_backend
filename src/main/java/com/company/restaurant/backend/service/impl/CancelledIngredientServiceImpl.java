package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.CancelledIngredientDTO;
import com.company.restaurant.backend.dto.CancelledIngredientFilterDTO;
import com.company.restaurant.backend.dto.CancelledIngredientReturnDTO;
import com.company.restaurant.backend.model.*;
import com.company.restaurant.backend.repository.CancelledIngredientRepository;
import com.company.restaurant.backend.repository.DishRepository;
import com.company.restaurant.backend.repository.WarehouseRepository;
import com.company.restaurant.backend.service.CancelledIngredientService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CancelledIngredientServiceImpl implements CancelledIngredientService {

    private final CancelledIngredientRepository cancelledIngredientRepository;
    private final DishRepository dishRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional
    public void logCancelledIngredients(Order order) {
        for (OrderItem item : order.getItems()) {
            int dishCount = item.getQuantity();

            for (DishIngredient dishIngredient : item.getDish().getIngredients()) {
                CancelledIngredient log = new CancelledIngredient();
                log.setOrder(order);
                log.setDish(item.getDish());
                log.setIngredient(dishIngredient.getIngredient());
                log.setDishCount(dishCount); // <-- добавлено
                log.setQuantity(dishIngredient.getQuantity() * dishCount);
                log.setCancelledAt(LocalDateTime.now());

                cancelledIngredientRepository.save(log);
            }
        }
    }


    @Override
    @Transactional
    public void logCancelledIngredientsForOrderItem(OrderItem item) {
        System.out.println("🚨 Логируем отменённые ингредиенты для блюда: " + item.getDishName());

        Dish dish = dishRepository.findByIdWithIngredients(item.getDish().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Блюдо не найдено или без ингредиентов"));


        int dishCount = item.getQuantity();

        if (dish.getIngredients() == null || dish.getIngredients().isEmpty()) {
            System.out.println("⚠️ Блюдо '" + dish.getName() + "' не содержит ингредиентов – логирование пропущено.");
            return;
        }

        for (DishIngredient ingredient : dish.getIngredients()) {
            CancelledIngredient cancelled = new CancelledIngredient();
            cancelled.setOrder(item.getOrder());
            cancelled.setDish(dish);
            cancelled.setIngredient(ingredient.getIngredient());
            cancelled.setDishCount(dishCount);
            cancelled.setQuantity(ingredient.getQuantity() * dishCount);
            cancelled.setCancelledAt(LocalDateTime.now());

            cancelledIngredientRepository.save(cancelled);
        }
    }


    @Override
    @Transactional
    public void logCancelledIngredientsPartial(OrderItem item, int cancelledQuantity) {
        System.out.println("Логируем отменённые ингредиенты для блюда: " + item.getDishName());
        Dish dish = dishRepository.findByIdWithIngredients(item.getDish().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Блюдо не найдено или без ингредиентов"));

        if (dish.getIngredients() == null || dish.getIngredients().isEmpty()) {
            System.out.println("Блюдо '" + dish.getName() + "' не содержит ингредиентов – логирование пропущено.");
            return;
        }

        for (DishIngredient ingredient : dish.getIngredients()) {
            CancelledIngredient cancelled = new CancelledIngredient();
            cancelled.setOrder(item.getOrder());
            cancelled.setDish(dish);
            cancelled.setDishCount(cancelledQuantity);
            cancelled.setIngredient(ingredient.getIngredient());
            cancelled.setQuantity(ingredient.getQuantity() * cancelledQuantity);
            cancelled.setCancelledAt(LocalDateTime.now());

            cancelledIngredientRepository.save(cancelled);
        }
    }


    @Override
    @Transactional
    public List<CancelledIngredientDTO> getAllCancelledIngredients() {
        return cancelledIngredientRepository.findAll().stream().map(ci -> {
            CancelledIngredientDTO dto = new CancelledIngredientDTO();
            dto.setId(ci.getId());
            dto.setOrderId(ci.getOrder().getId());
            dto.setDishId(ci.getDish().getId());
            dto.setDishName(ci.getDish().getName());
            dto.setDishCount(ci.getDishCount());
            dto.setIngredientId(ci.getIngredient().getId());
            dto.setIngredientName(ci.getIngredient().getName());
            dto.setQuantity(ci.getQuantity());
            dto.setCancelledAt(ci.getCancelledAt());
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAllCancelledIngredients() {
        cancelledIngredientRepository.deleteAll();
    }


    @Override
    @Transactional
    public void deleteByOrderId(Long orderId) {
        cancelledIngredientRepository.deleteByOrderId(orderId);
    }

    @Override
    @Transactional
    public void deleteByDishId(Long dishId) {
        cancelledIngredientRepository.deleteByDishId(dishId);
    }

    @Override
    @Transactional
    public void deleteByIngredientId(Long ingredientId) {
        cancelledIngredientRepository.deleteByIngredientId(ingredientId);
    }

    @Override
    @Transactional
    public void deleteBeforeDate(LocalDateTime before) {
        cancelledIngredientRepository.deleteByCancelledAtBefore(before);
    }

    @Override
    @Transactional
    public void deleteBetweenDates(LocalDateTime from, LocalDateTime to) {
        cancelledIngredientRepository.deleteByCancelledAtBetween(from, to);
    }


    @Override
    @Transactional
    public void returnToWarehouse(List<CancelledIngredientReturnDTO> itemsToReturn) {
        for (CancelledIngredientReturnDTO item : itemsToReturn) {
            CancelledIngredient cancelled = cancelledIngredientRepository.findById(item.cancelledIngredientId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отменённый ингредиент не найден (id=" + item.cancelledIngredientId() + ")"));

            Dish dish = cancelled.getDish();
            Warehouse warehouse = cancelled.getIngredient();

            int dishCountToReturn = item.dishCountToReturn();
            if (dishCountToReturn <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Количество возвращаемых блюд должно быть больше 0");
            }

            DishIngredient dishIngredient = dish.getIngredients().stream()
                    .filter(di -> di.getIngredient().getId().equals(warehouse.getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ингредиент не найден в составе блюда"));

            double returnQuantity = dishIngredient.getQuantity() * dishCountToReturn;

            if (returnQuantity > cancelled.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя вернуть больше, чем было отменено");
            }

            warehouse.setQuantity(warehouse.getQuantity() + returnQuantity);
            warehouse.setLastUpdated(LocalDateTime.now());

            if (returnQuantity == cancelled.getQuantity()) {
                cancelledIngredientRepository.delete(cancelled);
            } else {
                cancelled.setDishCount(cancelled.getDishCount() - dishCountToReturn);
                cancelled.setQuantity(dishIngredient.getQuantity() * cancelled.getDishCount());
            }
        }
    }


    @Override
    @Transactional
    public List<CancelledIngredientDTO> getFiltered(CancelledIngredientFilterDTO filter) {
        List<CancelledIngredient> items = cancelledIngredientRepository.findAll();

        if (filter.getOrderId() != null) {
            items = items.stream()
                    .filter(ci -> ci.getOrder().getId().equals(filter.getOrderId()))
                    .toList();
        }

        if (filter.getDishId() != null) {
            items = items.stream()
                    .filter(ci -> ci.getDish().getId().equals(filter.getDishId()))
                    .toList();
        }

        if ("quantity".equalsIgnoreCase(filter.getSortBy())) {
            if ("desc".equalsIgnoreCase(filter.getDirection())) {
                items = items.stream()
                        .sorted((a, b) -> Double.compare(b.getQuantity(), a.getQuantity()))
                        .toList();
            } else {
                items = items.stream()
                        .sorted((a, b) -> Double.compare(a.getQuantity(), b.getQuantity()))
                        .toList();
            }
        }

        return items.stream().map(ci -> {
            CancelledIngredientDTO dto = new CancelledIngredientDTO();
            dto.setId(ci.getId());
            dto.setOrderId(ci.getOrder().getId());
            dto.setDishId(ci.getDish().getId());
            dto.setDishName(ci.getDish().getName());
            dto.setDishCount(ci.getDishCount());
            dto.setIngredientId(ci.getIngredient().getId());
            dto.setIngredientName(ci.getIngredient().getName());
            dto.setQuantity(ci.getQuantity());
            dto.setCancelledAt(ci.getCancelledAt());
            return dto;
        }).toList();
    }






}

