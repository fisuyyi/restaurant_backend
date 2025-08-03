package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Фамилия не может быть пустой")
    @Size(max = 50, message = "Фамилия не может быть длиннее 50 символов")
    private String lastName;

    @NotBlank(message = "Имя не может быть пустым")
    @Size(max = 50, message = "Имя не может быть длиннее 50 символов")
    private String firstName;

    @Size(max = 50, message = "Отчество не может быть длиннее 50 символов")
    private String middleName;

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    @Size(max = 100, message = "Email не может быть длиннее 100 символов")
    private String email;

    @NotBlank(message = "Телефон обязателен")
    @Pattern(regexp = "\\+?[0-9\\-\\s]{10,15}", message = "Некорректный формат телефона")
    private String phone;

    private boolean isActive;

    @Column(name = "birth_date")
    @Past(message = "Дата рождения должна быть в прошлом")
    private LocalDate birthDate;

    @NotNull(message = "Дата регистрации обязательна")
    private LocalDateTime registrationDate;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("user-authData")
    private AuthData authData;

    @ManyToOne
    @JsonManagedReference
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    // Бронирования, созданные клиентом
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Booking> bookings;

    // Бронирования, обработанные менеджером
    @OneToMany(mappedBy = "manager", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Booking> managedBookings;

    // Заказы, оформленные официантом
    @OneToMany(mappedBy = "waiter", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Order> managedOrders;

    // Отзывы, оставленные клиентом
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Review> clientReviews;

    // Отзывы об официанте
    @OneToMany(mappedBy = "waiter", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Review> receivedReviews;

    // Обращения клиента
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ClientRequest> clientRequests;

    // Действия пользователя в системе
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<SystemAction> systemActions;

    // Программа лояльности клиента
    @OneToOne(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private LoyaltyProgram loyaltyProgram;

    // Транзакции программы лояльности клиента
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<LoyaltyTransaction> loyaltyTransactions;

    // История изменений заказов, совершенных пользователем
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OrderHistory> orderHistories;


    @PrePersist
    protected void onCreate() {
        registrationDate = LocalDateTime.now();
    }
}
