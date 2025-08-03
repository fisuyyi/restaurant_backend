package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataLoginDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataPasswordDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretQuestionDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretAnswerDTO;
import com.company.restaurant.backend.model.AuthData;

import java.util.Map;
import java.util.Optional;

public interface AuthDataService {
    Optional<AuthDataDTO> findById(Long id);
    Optional<AuthDataDTO> findByLogin(String login);
    AuthData updateLogin(Long id, AuthDataLoginDTO authDataLoginDTO);
    AuthData updatePassword(Long id, AuthDataPasswordDTO authDataPasswordDTO);
    AuthData updateSecretAnswer(Long id, AuthDataSecretAnswerDTO authDataSecretAnswerDTO);
    AuthData updateSecretQuestion(Long id, AuthDataSecretQuestionDTO authDataSecretQuestionDTO);
    Optional<AuthData> findByUserEmail(String email);
    Optional<AuthData> findByUserId(Long userId);
    Map<String, String> updateLoginAndIssueTokens(Long id, AuthDataLoginDTO loginDTO);
    void updatePasswordWithOld(Long id, String oldPassword, String newPassword);
}
