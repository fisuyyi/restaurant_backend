package com.company.restaurant.backend.dto.LoyaltyProgram;

public record LoyaltyLevelInfoDTO(
        String currentLevel,
        int currentPoints,
        String nextLevel,
        int pointsToNextLevel
) {}

