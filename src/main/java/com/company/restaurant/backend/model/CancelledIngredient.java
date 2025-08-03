package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "cancelled_ingredient")
public class CancelledIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "dish_id")
    private Dish dish;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ingredient_id")
    private Warehouse ingredient;

    @Column(nullable = false)
    private double quantity;

    @Column(nullable = false)
    private int dishCount;


    @Column(nullable = false)
    private LocalDateTime cancelledAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private Order order;
}
