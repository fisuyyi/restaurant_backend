package com.company.restaurant.backend.dto.AuthDataDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SecretQuestionDTO {
    private Long id;

    @NotBlank(message = "Содержание секретного вопроса не может быть пустым")
    private String content;
}
