package com.company.restaurant.backend.dto.Warehouse;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarehouseDTO {
    private Long id;
    private String name;
    private double quantity;
    private Long unitId;
    private double minQuantity;
    private LocalDateTime lastUpdated;
}
