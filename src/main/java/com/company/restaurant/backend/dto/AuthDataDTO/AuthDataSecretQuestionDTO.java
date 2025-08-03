package com.company.restaurant.backend.dto.AuthDataDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthDataSecretQuestionDTO {
    @NotNull(message = "ID секретного вопроса обязателен")
    private Long secretQuestionId;
}
