package com.company.restaurant.backend.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PaymentMethodDTO {
    private Long id;
    private String name;
    private boolean active;
}
