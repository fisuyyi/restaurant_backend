package com.company.restaurant.backend.dto.Warehouse;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MeasurementUnitDTO {
    private Long id;
    private String name;
}


