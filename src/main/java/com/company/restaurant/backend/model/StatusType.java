package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "status_type", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class StatusType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название типа статуса обязательно")
    @Column(unique = true)
    private String name;

    @OneToMany(mappedBy = "statusType")
    @JsonBackReference
    private List<Status> statuses;
}

