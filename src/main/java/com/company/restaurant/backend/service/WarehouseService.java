package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Warehouse.WarehouseDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;

public interface WarehouseService {
    WarehouseDTO create(WarehouseDTO dto);
    WarehouseDTO update(Long id, WarehouseDTO dto);
    void delete(Long id);
    WarehouseDTO getById(Long id);
    List<WarehouseDTO> getAll();
    WarehouseDTO increaseQuantity(Long id, double amount);
    WarehouseDTO decreaseQuantity(Long id, double amount);

    Page<WarehouseDTO> getPaged(String name, Long unitId,
                                Double quantityMin, Double quantityMax,
                                Double minQuantityMin, Double minQuantityMax,
                                LocalDateTime updatedAfter, LocalDateTime updatedBefore,
                                int page, int size, String sortBy, String direction);
}
