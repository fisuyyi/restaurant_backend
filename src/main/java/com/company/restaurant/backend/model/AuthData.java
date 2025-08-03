package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "auth_data")
public class AuthData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Логин обязателен")
    @Size(min = 5, max = 50, message = "Логин должен содержать от 5 до 50 символов")
    @Column(unique = true)  // Делаем логин уникальным
    private String login;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 8, message = "Пароль должен содержать минимум 8 символов")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[!@#$%^&*]).{8,}$",
            message = "Пароль должен содержать минимум 8 символов, одну заглавную букву и один спецсимвол")
    private String password;

    @NotBlank(message = "Ответ на секретный вопрос обязателен")
    @Size(max = 255, message = "Ответ не может быть длиннее 255 символов")
    private String secretAnswer;

    @ManyToOne
    @JoinColumn(name = "secret_question_id", nullable = false)
    @JsonManagedReference
    private SecretQuestion secretQuestion;

    private boolean emailConfirmed = false; // ✅ Подтвержден ли email

    private String emailConfirmationCode;   // ✅ Код подтверждения (например, 6 цифр)

    private LocalDateTime emailCodeSentAt;

    @Column(name = "pending_new_email")
    private String pendingNewEmail;


    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference("user-authData")
    private User user;
}
