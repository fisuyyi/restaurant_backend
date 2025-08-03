package com.company.restaurant.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReviewDTO {
    private Long id;
    private Long clientId;
    private Long orderId;
    private Long dishId;
    private Long waiterId;

    @Min(value = 1, message = "Рейтинг должен быть от 1 до 5")
    @Max(value = 5, message = "Рейтинг должен быть от 1 до 5")
    private int rating;

    @NotBlank(message = "Комментарий не может быть пустым")
    private String comment;

    @NotNull(message = "Дата и время отзыва обязательны")
    private LocalDateTime dateTime;

    private boolean confirmed;

    // 👇 Дополнительно
    private String dishName;
    private String waiterFullName;

    private String clientFullName;
    private String orderNumber;
    private String contact;

}

