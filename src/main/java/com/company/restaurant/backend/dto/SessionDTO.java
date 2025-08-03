package com.company.restaurant.backend.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.Instant;

@Data
@AllArgsConstructor
public class SessionDTO {
    private Long userId;
    private String email;
    private String login;
    private String firstName;
    private String lastName;
    private String middleName;
    private Instant expiryDate;
    private Instant createdAt;

    public SessionDTO(Long userId, String email, String login, String firstName, String lastName, String middleName,
                      Instant expiryDate, long durationMs) {
        this.userId = userId;
        this.email = email;
        this.login = login;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.expiryDate = expiryDate;
        this.createdAt = expiryDate.minusMillis(durationMs);
    }
}
