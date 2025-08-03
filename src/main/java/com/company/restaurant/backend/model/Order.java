package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "orders")  // "order" - зарезервированное слово в SQL, поэтому используем "orders"
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "waiter_id", nullable = false)
    private User waiter;  // Официант, оформивший заказ

    @NotNull(message = "Дата и время заказа обязательны")
    private LocalDateTime orderDateTime;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod paymentMethod;

    @Min(value = 0, message = "Сумма заказа не может быть отрицательной")
    @Column(nullable = false)
    private double totalAmount;

    @Min(value = 0, message = "Чаевые не могут быть отрицательными")
    @Column(nullable = true)
    private Double tips;

    @Min(value = 0, message = "Количество бонусов не может быть отрицательным")
    @Column(nullable = true)
    private Integer loyaltyPoints;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL) // Убрали orphanRemoval
    private List<OrderHistory> orderHistory;
}
