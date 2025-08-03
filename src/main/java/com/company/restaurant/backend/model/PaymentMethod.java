package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "payment_methods")
public class PaymentMethod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название метода оплаты не может быть пустым")
    @Column(unique = true, nullable = false)
    private String name;  // Например: "Карта", "Наличные", "Онлайн"

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
