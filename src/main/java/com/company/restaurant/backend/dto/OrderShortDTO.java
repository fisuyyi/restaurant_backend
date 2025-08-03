package com.company.restaurant.backend.dto;

public record OrderShortDTO(
        Long id,
        String createdAt // или LocalDateTime, если нужно
) {}
