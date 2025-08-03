package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "restaurant_table", uniqueConstraints = @UniqueConstraint(columnNames = {"tableNumber", "zone_id"}))
public class RestaurantTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value = 1, message = "Номер столика должен быть положительным числом")
    private int tableNumber;

    @Min(value = 1, message = "Количество мест должно быть не менее 1")
    @Column(nullable = false)
    private int seats;

    @ManyToOne
    @JoinColumn(name = "zone_id", nullable = false)
    @JsonIgnore
    private Zone zone;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @Column(length = 255, nullable = true)
    private String photo;

    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL)
    private List<Booking> bookings; // Связь с бронированиями
}
