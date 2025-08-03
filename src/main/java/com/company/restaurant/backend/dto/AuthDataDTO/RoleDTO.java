package com.company.restaurant.backend.dto.AuthDataDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleDTO {
    private Long id;

    @NotBlank(message = "Название роли не может быть пустым")
    private String name;
}
