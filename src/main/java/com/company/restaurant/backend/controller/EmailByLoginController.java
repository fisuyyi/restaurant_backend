package com.company.restaurant.backend.controller;


import com.company.restaurant.backend.dto.UserEmailDTO;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.AuthDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
public class EmailByLoginController {
    private final AuthDataRepository authDataRepository;

    @GetMapping("/email-by-login/{login}")
    public ResponseEntity<UserEmailDTO> getEmailByLogin(@PathVariable String login) {
        AuthData authData = authDataRepository.findByLogin(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));

        User user = authData.getUser();
        return ResponseEntity.ok(new UserEmailDTO(user.getId(), user.getEmail()));
    }
}
