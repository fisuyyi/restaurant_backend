package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "warehouse")
public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название продукта обязательно")
    private String name;

    @Min(value = 0, message = "Количество не может быть отрицательным")
    private double quantity;

    @ManyToOne
    @JoinColumn(name = "unit_id", nullable = false)
    private MeasurementUnit unit;

    @Min(value = 0, message = "Минимальное количество не может быть отрицательным")
    private double minQuantity;

    @NotNull(message = "Дата последнего обновления обязательна")
    private LocalDateTime lastUpdated;

    @OneToMany(mappedBy = "ingredient", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DishIngredient> ingredients; // Связь с ингредиентами
}
