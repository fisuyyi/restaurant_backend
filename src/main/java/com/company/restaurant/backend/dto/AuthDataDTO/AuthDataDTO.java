package com.company.restaurant.backend.dto.AuthDataDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthDataDTO {
    private Long id;
    private String login;
    private String password;
    private String secretAnswer;
    private Long secretQuestionId;
}
