package com.company.restaurant.backend.dto.AuthDataDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthDataLoginDTO {
    @NotBlank(message = "Логин обязателен")
    @Size(min = 4, max = 20, message = "Логин должен содержать от 4 до 20 символов")
    private String newLogin;
}
