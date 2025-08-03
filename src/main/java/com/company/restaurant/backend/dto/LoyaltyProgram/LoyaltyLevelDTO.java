package com.company.restaurant.backend.dto.LoyaltyProgram;

import lombok.Data;

@Data
public class LoyaltyLevelDTO {
    private Long id;
    private String name;
    private int minPoints;
    private double accrualRate;
}
