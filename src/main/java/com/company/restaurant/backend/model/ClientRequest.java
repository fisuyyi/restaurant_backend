package com.company.restaurant.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "client_request")
public class ClientRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;

    @NotBlank(message = "Сообщение не может быть пустым")
    private String message;

    @ManyToOne
    @JoinColumn(name = "status_id", nullable = false)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = true)
    private Order order;

    @NotNull(message = "Дата и время создания обязательны")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "request_type_id", nullable = false)
    private RequestType requestType;

    @Column(length = 2000)
    private String response; // Ответ от менеджера/админа


}
