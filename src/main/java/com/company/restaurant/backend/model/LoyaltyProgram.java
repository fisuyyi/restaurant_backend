package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "loyalty_program")
public class LoyaltyProgram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @OneToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @Min(value = 0, message = "Количество баллов не может быть отрицательным")
    private int points;

    @ManyToOne
    @JoinColumn(name = "level_id", nullable = false)
    private LoyaltyLevel level;



}
