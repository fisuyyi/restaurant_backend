package com.company.restaurant.backend.dto;

import lombok.*;

import java.time.LocalDateTime;

@Setter
@Data
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ClientRequestDTO {
    private Long id;
    private Long clientId;
    private String clientName;
    private String clientPhone;
    private String clientEmail;

    private String message;

    private Long statusId;
    private String statusName;

    private Long requestTypeId;
    private String requestTypeName;

    private Long orderId;

    private LocalDateTime createdAt;

    private String response;

}
