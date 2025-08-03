package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "order_history")
public class OrderHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "old_status_id", nullable = false)
    private Status oldStatus;

    @ManyToOne
    @JoinColumn(name = "new_status_id", nullable = false)
    private Status newStatus;

    @NotNull(message = "Дата и время изменения обязательны")
    private LocalDateTime changeDateTime;
}
