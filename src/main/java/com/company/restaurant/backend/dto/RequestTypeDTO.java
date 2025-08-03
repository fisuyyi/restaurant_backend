package com.company.restaurant.backend.dto;

import lombok.*;

@Setter
@Data
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RequestTypeDTO {
    private Long id;
    private String name;
    private boolean active;
}
