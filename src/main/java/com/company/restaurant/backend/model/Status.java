package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "status", uniqueConstraints = @UniqueConstraint(columnNames = {"content", "status_type_id"}))
public class Status {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Содержание статуса не может быть пустым")
    @Size(max = 100, message = "Содержание статуса не может быть длиннее 100 символов")
    private String content;

    @ManyToOne
    @JoinColumn(name = "status_type_id", nullable = false)
    private StatusType statusType;

    // Связи с другими таблицами

    @OneToMany(mappedBy = "status")
    @JsonBackReference
    private List<Booking> bookings; // Статусы бронирования

    @OneToMany(mappedBy = "status")
    @JsonBackReference
    private List<Order> orders; // Статусы заказов

    @OneToMany(mappedBy = "status")
    @JsonBackReference
    private List<ClientRequest> clientRequests; // Статусы обращений клиентов

    @OneToMany(mappedBy = "status")
    @JsonBackReference
    private List<RestaurantTable> tables; // Статусы столиков

    @OneToMany(mappedBy = "oldStatus")
    @JsonBackReference
    private List<OrderHistory> orderHistoriesOld; // Старые статусы заказов в истории

    @OneToMany(mappedBy = "newStatus")
    @JsonBackReference
    private List<OrderHistory> orderHistoriesNew; // Новые статусы заказов в истории

    @OneToMany(mappedBy = "status", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AuthHistory> authHistoryRecords = new ArrayList<>();

}

