package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataLoginDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataPasswordDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretQuestionDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretAnswerDTO;
import com.company.restaurant.backend.dto.PasswordUpdateWithOldDTO;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.service.AuthDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthDataController {
    private final AuthDataService authDataService;

    @GetMapping("/{id}")
    public ResponseEntity<AuthDataDTO> getAuthData(@PathVariable Long id) {
        Optional<AuthDataDTO> authData = authDataService.findById(id);
        return authData.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<AuthDataDTO> getByUserId(@PathVariable Long userId) {
        return authDataService.findByUserId(userId)
                .map(authData -> {
                    AuthDataDTO dto = new AuthDataDTO(
                            authData.getId(),
                            authData.getLogin(),
                            authData.getPassword(),
                            authData.getSecretAnswer(),
                            authData.getSecretQuestion() != null ? authData.getSecretQuestion().getId() : null
                    );
                    return ResponseEntity.ok(dto);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }




    @PutMapping("/{id}/login")
    public ResponseEntity<AuthData> updateLogin(@PathVariable Long id,
                                                @Valid @RequestBody AuthDataLoginDTO loginDTO) {
        return ResponseEntity.ok(authDataService.updateLogin(id, loginDTO));
    }


    @PutMapping("/{id}/password")
    public ResponseEntity<AuthData> updatePassword(@PathVariable Long id,
                                                   @Valid @RequestBody AuthDataPasswordDTO passwordDTO) {
        return ResponseEntity.ok(authDataService.updatePassword(id, passwordDTO));
    }


    @PutMapping("/{id}/password-check")
    public ResponseEntity<Void> updatePasswordWithOld(
            @PathVariable Long id,
            @RequestBody PasswordUpdateWithOldDTO dto
    ) {
        authDataService.updatePasswordWithOld(id, dto.oldPassword(), dto.newPassword());
        return ResponseEntity.ok().build();
    }



    @PutMapping("/{id}/secretAnswer")
    public ResponseEntity<AuthData> updateSecretAnswer(@PathVariable Long id,
                                                       @Valid @RequestBody AuthDataSecretAnswerDTO secretAnswerDTO) {
        return ResponseEntity.ok(authDataService.updateSecretAnswer(id, secretAnswerDTO));
    }


    @PutMapping("/{id}/secretQuestion")
    public ResponseEntity<AuthData> updateSecretQuestion(@PathVariable Long id,
                                                         @Valid @RequestBody AuthDataSecretQuestionDTO secretQuestionDTO) {
        return ResponseEntity.ok(authDataService.updateSecretQuestion(id, secretQuestionDTO));
    }


    @PutMapping("/{id}/login-with-tokens")
    public ResponseEntity<Map<String, String>> updateLoginAndTokens(
            @PathVariable Long id,
            @RequestBody AuthDataLoginDTO loginDTO) {
        return ResponseEntity.ok(authDataService.updateLoginAndIssueTokens(id, loginDTO));
    }

}
