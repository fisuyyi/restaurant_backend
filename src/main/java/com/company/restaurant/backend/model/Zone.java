package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "zone")
public class Zone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название зоны обязательно")
    @Size(max = 100, message = "Название зоны не может быть длиннее 100 символов")
    @Column(unique = true, nullable = false)
    private String name;

    @Size(max = 255, message = "Описание не может быть длиннее 255 символов")
    @Column(nullable = true)
    private String description;

    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL)
    private List<RestaurantTable> tables; // Связь с таблицей "Столики"
}
