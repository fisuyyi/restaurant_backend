package com.company.restaurant.backend.dto.Status;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StatusDTO(
        Long id,

        @NotBlank(message = "Содержание статуса не может быть пустым")
        @Size(max = 100, message = "Содержание статуса не может быть длиннее 100 символов")
        String content,

        Long statusTypeId
) {}
