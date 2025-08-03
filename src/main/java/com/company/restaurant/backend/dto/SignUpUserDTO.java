package com.company.restaurant.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SignUpUserDTO {
    @NotBlank(message = "Логин обязателен")
    @Size(min = 5, max = 50, message = "Логин должен содержать от 5 до 50 символов")
    private String login;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 8, message = "Пароль должен содержать минимум 8 символов")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[!@#$%^&*]).{8,}$",
            message = "Пароль должен содержать минимум 8 символов, одну заглавную букву и один спецсимвол")
    private String password;

    @NotBlank(message = "Ответ на секретный вопрос обязателен")
    @Size(max = 255, message = "Ответ не может быть длиннее 255 символов")
    private String secretAnswer;

    @NotNull(message = "ID секретного вопроса обязателен")
    private Long secretQuestionId;

    @NotBlank(message = "Имя обязательно")
    @Size(max = 50, message = "Имя не может быть длиннее 50 символов")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна")
    @Size(max = 50, message = "Фамилия не может быть длиннее 50 символов")
    private String lastName;

    @Size(max = 50, message = "Отчество не может быть длиннее 50 символов")
    private String middleName;

    @NotBlank(message = "Телефон обязателен")
    @Pattern(regexp = "\\+?[0-9\\-\\s]{10,15}",
            message = "Некорректный формат телефона. Допустимы цифры, пробелы, дефисы, +")
    private String phone;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    @Size(max = 100, message = "Email не может быть длиннее 100 символов")
    private String email;

    @NotNull(message = "Дата рождения обязательна")
    @Past(message = "Дата рождения должна быть в прошлом")
    private LocalDate birthDate;
}
