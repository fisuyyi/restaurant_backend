package com.company.restaurant.backend.dto.AuthDataDTO;

public record EmailConfirmationRequest(
        String email,
        String code
) {}

