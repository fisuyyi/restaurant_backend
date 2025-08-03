package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.AuthDataDTO.SecretQuestionDTO;
import java.util.List;

public interface SecretQuestionService {
    SecretQuestionDTO createSecretQuestion(SecretQuestionDTO secretQuestionDTO);
    List<SecretQuestionDTO> getAllSecretQuestions();
    SecretQuestionDTO getSecretQuestionById(Long id);
    SecretQuestionDTO updateSecretQuestion(Long id, SecretQuestionDTO secretQuestionDTO);
    void deleteSecretQuestion(Long id);
}
