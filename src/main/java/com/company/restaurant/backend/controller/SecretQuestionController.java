package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.AuthDataDTO.SecretQuestionDTO;
import com.company.restaurant.backend.service.SecretQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/secret-questions")
@RequiredArgsConstructor
public class SecretQuestionController {

    private final SecretQuestionService secretQuestionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SecretQuestionDTO> createSecretQuestion(@RequestBody SecretQuestionDTO secretQuestionDTO) {
        return ResponseEntity.ok(secretQuestionService.createSecretQuestion(secretQuestionDTO));
    }

    @GetMapping
    public ResponseEntity<List<SecretQuestionDTO>> getAllSecretQuestions() {
        return ResponseEntity.ok(secretQuestionService.getAllSecretQuestions());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<SecretQuestionDTO> getSecretQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(secretQuestionService.getSecretQuestionById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SecretQuestionDTO> updateSecretQuestion(@PathVariable Long id,
                                                                  @RequestBody SecretQuestionDTO secretQuestionDTO) {
        return ResponseEntity.ok(secretQuestionService.updateSecretQuestion(id, secretQuestionDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteSecretQuestion(@PathVariable Long id) {
        secretQuestionService.deleteSecretQuestion(id);
        return ResponseEntity.ok("Секретный вопрос удален");
    }
}
