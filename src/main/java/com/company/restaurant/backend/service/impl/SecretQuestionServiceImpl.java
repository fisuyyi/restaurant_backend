package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.AuthDataDTO.SecretQuestionDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.exception.ValidationException;
import com.company.restaurant.backend.model.SecretQuestion;
import com.company.restaurant.backend.repository.SecretQuestionRepository;
import com.company.restaurant.backend.service.SecretQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SecretQuestionServiceImpl implements SecretQuestionService {

    private final SecretQuestionRepository secretQuestionRepository;

    @Override
    public SecretQuestionDTO createSecretQuestion(SecretQuestionDTO secretQuestionDTO) {
        SecretQuestion secretQuestion = new SecretQuestion();
        secretQuestion.setContent(secretQuestionDTO.getContent());
        SecretQuestion savedQuestion = secretQuestionRepository.save(secretQuestion);
        return mapToDTO(savedQuestion);
    }

    @Override
    public List<SecretQuestionDTO> getAllSecretQuestions() {
        return secretQuestionRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SecretQuestionDTO getSecretQuestionById(Long id) {
        SecretQuestion secretQuestion = secretQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Секретный вопрос не найден"));
        return mapToDTO(secretQuestion);
    }

    @Override
    public SecretQuestionDTO updateSecretQuestion(Long id, SecretQuestionDTO secretQuestionDTO) {
        SecretQuestion secretQuestion = secretQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Секретный вопрос не найден"));

        secretQuestion.setContent(secretQuestionDTO.getContent());
        SecretQuestion updatedQuestion = secretQuestionRepository.save(secretQuestion);
        return mapToDTO(updatedQuestion);
    }

    @Override
    public void deleteSecretQuestion(Long id) {
        SecretQuestion secretQuestion = secretQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Секретный вопрос не найден"));

        if (!secretQuestion.getAuthDataList().isEmpty()) {
            throw new ValidationException("Невозможно удалить секретный вопрос, так как он используется в AuthData");
        }

        secretQuestionRepository.delete(secretQuestion);
    }

    private SecretQuestionDTO mapToDTO(SecretQuestion secretQuestion) {
        SecretQuestionDTO dto = new SecretQuestionDTO();
        dto.setId(secretQuestion.getId());
        dto.setContent(secretQuestion.getContent());
        return dto;
    }
}
