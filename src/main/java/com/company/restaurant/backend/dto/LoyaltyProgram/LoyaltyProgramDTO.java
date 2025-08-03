package com.company.restaurant.backend.dto.LoyaltyProgram;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LoyaltyProgramDTO {
    private Long id;
    private Long clientId;
    private int points;
    private Long levelId;

    private String clientName;
    private String clientPhone;
    private String clientEmail;
    private String levelName;
    @JsonProperty("isActive")
    private boolean isActive;

}
