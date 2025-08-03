package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "loyalty_transaction")
public class LoyaltyTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = true)
    private Order order;

    @Min(value = 0, message = "Количество баллов не может быть отрицательным")
    private int points;

    @NotNull(message = "Тип транзакции обязателен")
    private boolean isCredit;

    @NotNull(message = "Дата и время обязательны")
    private LocalDateTime dateTime;

    private LocalDate expirationDate;

    @NotNull(message = "Флаг несгораемых баллов обязателен")
    private boolean isNonExpiring;
}
