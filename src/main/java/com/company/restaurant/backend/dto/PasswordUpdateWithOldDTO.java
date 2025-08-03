package com.company.restaurant.backend.dto;

public record PasswordUpdateWithOldDTO(
        String oldPassword,
        String newPassword
) {}
