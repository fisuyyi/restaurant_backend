package com.company.restaurant.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantTableDTO {
    private Long id;
    private Long zoneId;
    private String zoneName; // ✅ добавлено поле
    private int tableNumber;
    private int seats;
    private Long statusId;
    private String photo;
}

