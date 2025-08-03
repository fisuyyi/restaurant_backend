package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "loyalty_level")
public class LoyaltyLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название уровня обязательно")
    private String name;

    @Min(value = 0, message = "Минимальное количество баллов не может быть отрицательным")
    private int minPoints;

    @DecimalMin(value = "0.01", inclusive = true, message = "Коэффициент начисления должен быть положительным")
    private double accrualRate;


    @OneToMany(mappedBy = "level", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoyaltyProgram> loyaltyPrograms; // Связь с программами лояльности
}
