package com.company.restaurant.backend.dto.Status;

import jakarta.validation.constraints.NotBlank;

public record StatusTypeDTO(
        Long id,

        @NotBlank(message = "Название типа статуса обязательно")
        String name
) {}
