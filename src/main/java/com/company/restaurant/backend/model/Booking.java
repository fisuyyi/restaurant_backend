package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = true)
    private User client;

    @Size(max = 100, message = "Имя гостя не может быть длиннее 100 символов")
    @Column(nullable = true)
    private String guestName;

    @Pattern(regexp = "\\+?[0-9\\-\\s]{10,15}", message = "Некорректный формат телефона гостя")
    @Column(nullable = true)
    private String guestPhone;

    @ManyToOne
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @NotNull(message = "Дата и время бронирования обязательны")
    private LocalDateTime bookingDate;

    @NotNull(message = "Дата окончания бронирования обязательна")
    private LocalDateTime endBookingDate;

    @Min(value = 1, message = "Количество человек должно быть не менее 1")
    private int peopleCount;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "manager_id", nullable = true)
    private User manager;

    @Size(max = 255, message = "Комментарий не может быть длиннее 255 символов")
    @Column(nullable = true)
    private String comment;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<Order> orders; // Связь с заказами
}
