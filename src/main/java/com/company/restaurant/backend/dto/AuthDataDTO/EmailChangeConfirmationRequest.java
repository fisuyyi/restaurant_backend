package com.company.restaurant.backend.dto.AuthDataDTO;


import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EmailChangeConfirmationRequest {
    private String oldEmail;
    private String newEmail;
    private String code;
}
