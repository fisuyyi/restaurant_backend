package com.company.restaurant.backend.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthHistoryDTO {
    private Long id;
    private Long userId;
    private String userName;
    private String ipAddress;
    private String userAgent;
    private Instant createdAt;
    private String statusName;
}



