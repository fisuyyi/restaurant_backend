package com.company.restaurant.backend.dto.AuthDataDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthDataSecretAnswerDTO {
    @NotBlank(message = "Секретный ответ обязателен")
    @Size(min = 3, message = "Секретный ответ должен содержать минимум 3 символа")
    private String newSecretAnswer;
}
