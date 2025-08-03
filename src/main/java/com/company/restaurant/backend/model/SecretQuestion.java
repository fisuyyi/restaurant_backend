package com.company.restaurant.backend.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "secret_question")
public class SecretQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Содержание секретного вопроса не может быть пустым")
    private String content;

    @OneToMany(mappedBy = "secretQuestion", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private List<AuthData> authDataList;
}
