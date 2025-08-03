package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataLoginDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataPasswordDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretQuestionDTO;
import com.company.restaurant.backend.dto.AuthDataDTO.AuthDataSecretAnswerDTO;
import com.company.restaurant.backend.model.AuthData;
import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.model.SecretQuestion;
import com.company.restaurant.backend.repository.AuthDataRepository;
import com.company.restaurant.backend.repository.SecretQuestionRepository;
import com.company.restaurant.backend.security.JwtUtils;
import com.company.restaurant.backend.service.AuthDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthDataServiceImpl implements AuthDataService {

    private final AuthDataRepository authDataRepository;
    private final SecretQuestionRepository secretQuestionRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenServiceImpl refreshTokenService;
    private final JwtUtils jwtUtils;


    @Autowired
    public AuthDataServiceImpl(AuthDataRepository authDataRepository,
                               SecretQuestionRepository secretQuestionRepository,
                               PasswordEncoder passwordEncoder, RefreshTokenServiceImpl refreshTokenService, JwtUtils jwtUtils) {
        this.authDataRepository = authDataRepository;
        this.secretQuestionRepository = secretQuestionRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public Optional<AuthData> findByUserEmail(String email) {
        return authDataRepository.findByUser_Email(email);
    }

    @Override
    public Optional<AuthData> findByUserId(Long userId) {
        return authDataRepository.findByUser_Id(userId);
    }


    @Override
    public Optional<AuthDataDTO> findById(Long id) {
        return authDataRepository.findById(id).map(this::convertToDto);
    }

    @Override
    public Optional<AuthDataDTO> findByLogin(String login) {
        return authDataRepository.findByLogin(login).map(this::convertToDto);
    }

    @Override
    public AuthData updateLogin(Long id, AuthDataLoginDTO loginDTO) {
        AuthData authData = authDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учётные данные не найдены"));

        if (authDataRepository.findByLogin(loginDTO.getNewLogin()).isPresent()) {
            throw new RuntimeException("Логин уже используется");
        }

        authData.setLogin(loginDTO.getNewLogin());
        return authDataRepository.save(authData);
    }


    public Map<String, String> updateLoginAndIssueTokens(Long id, AuthDataLoginDTO loginDTO) {
        AuthData authData = authDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учётные данные не найдены"));

        if (authDataRepository.findByLogin(loginDTO.getNewLogin()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Логин уже используется");
        }

        // 🟢 Обновляем логин
        authData.setLogin(loginDTO.getNewLogin());
        authDataRepository.save(authData);

        // 🔴 Удаляем старые refresh-токены
        refreshTokenService.deleteByUser(authData.getUser());

        // 🟢 Генерируем новые токены
        String accessToken = jwtUtils.generateToken(loginDTO.getNewLogin());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(authData.getUser());

        // Возвращаем оба токена
        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken.getToken()
        );
    }


    @Override
    public AuthData updatePassword(Long id, AuthDataPasswordDTO passwordDTO) {
        AuthData authData = authDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учётные данные не найдены"));

        authData.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
        return authDataRepository.save(authData);
    }



    @Override
    public AuthData updateSecretAnswer(Long id, AuthDataSecretAnswerDTO secretAnswerDTO) {
        AuthData authData = authDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учётные данные не найдены"));

        authData.setSecretAnswer(passwordEncoder.encode(secretAnswerDTO.getNewSecretAnswer())); // Хешируем ответ
        return authDataRepository.save(authData);
    }


    @Override
    public AuthData updateSecretQuestion(Long id, AuthDataSecretQuestionDTO secretQuestionDTO) {
        AuthData authData = authDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учётные данные не найдены"));

        SecretQuestion secretQuestion = secretQuestionRepository.findById(secretQuestionDTO.getSecretQuestionId())
                .orElseThrow(() -> new RuntimeException("Секретный вопрос не найден"));

        authData.setSecretQuestion(secretQuestion);
        return authDataRepository.save(authData);
    }

    @Override
    public void updatePasswordWithOld(Long id, String oldPassword, String newPassword) {
        AuthData auth = authDataRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Учётные данные не найдены"));

        if (!passwordEncoder.matches(oldPassword, auth.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Старый пароль неверный");
        }

        auth.setPassword(passwordEncoder.encode(newPassword));
        authDataRepository.save(auth);
    }




    private AuthDataDTO convertToDto(AuthData authData) {
        return new AuthDataDTO(
                authData.getId(),
                authData.getLogin(),
                authData.getPassword(), // Можно скрыть, если не нужно передавать
                authData.getSecretAnswer(), // Можно скрыть, если не нужно передавать
                authData.getSecretQuestion() != null ? authData.getSecretQuestion().getId() : null
        );
    }
}
