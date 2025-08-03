package com.company.restaurant.backend.dto.LoyaltyProgram;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LoyaltyTransactionDTO {
    private Long id;
    private Long clientId;
    private String clientName;
    private String clientEmail;
    private String clientPhone;
    private Long orderId;
    private int points;

    @JsonProperty("credit")
    private boolean credit;

    private LocalDateTime dateTime;
    private LocalDate expirationDate;

    @JsonProperty("nonExpiring")
    private boolean nonExpiring;

    private boolean birthdayBonus;

}

