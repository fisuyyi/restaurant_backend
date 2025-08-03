package com.company.restaurant.backend.payload;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class JwtResponse {
    private String token;          // Access Token (JWT)
    private String tokenType;      // Например, "Bearer"
    private String refreshToken;   // Refresh Token
    private String role;
    private Long userId;
    private boolean emailConfirmed;
}
