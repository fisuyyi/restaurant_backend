package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.model.User;
import com.company.restaurant.backend.repository.RefreshTokenRepository;
import com.company.restaurant.backend.service.IRefreshTokenService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements IRefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.refresh.expiration}")
    private long refreshTokenDurationMs;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public void deleteByToken(String rawToken) {
        findByToken(rawToken)
                .ifPresent(refreshTokenRepository::delete);
    }



    @Override
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);

        String rawToken = UUID.randomUUID().toString(); // Генерируем оригинальный токен
        String hashedToken = passwordEncoder.encode(rawToken); // Хешируем перед сохранением

        refreshToken.setToken(hashedToken); // Сохраняем в БД только хеш
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));

        refreshTokenRepository.save(refreshToken); // Сохраняем в БД


        // Возвращаем клиенту оригинальный токен
        RefreshToken responseToken = new RefreshToken();
        responseToken.setToken(rawToken);
        responseToken.setExpiryDate(refreshToken.getExpiryDate());

        return responseToken;
    }





    @Override
    public boolean isValid(RefreshToken refreshToken) {
        return refreshToken.getExpiryDate().isAfter(Instant.now());
    }

    @Override
    public Optional<RefreshToken> findByToken(String rawToken) {
        return refreshTokenRepository.findAll().stream()
                .peek(token -> System.out.println("Сравниваем: " + rawToken + " с " + token.getToken()))
                .filter(token -> passwordEncoder.matches(rawToken, token.getToken()))
                .findFirst();
    }




    @Override
    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }


    @Transactional
    public void deleteAllExceptCurrent(String token) {
        RefreshToken currentToken = findByToken(token)
                .orElseThrow(() -> new RuntimeException("Токен не найден"));

        List<RefreshToken> allTokens = refreshTokenRepository.findByUser(currentToken.getUser());

        allTokens.stream()
                .filter(t -> !t.equals(currentToken)) // Удаляем все, кроме текущего
                .forEach(refreshTokenRepository::delete);
    }

    private static final int MAX_SESSIONS = 2; // Ограничение на 5 устройств

    public void enforceTokenLimit(User user) {
        List<RefreshToken> tokens = refreshTokenRepository.findByUserOrderByExpiryDateAsc(user);

        if (tokens.size() >= MAX_SESSIONS) {
            refreshTokenRepository.delete(tokens.get(0)); // Удаляем самый старый токен
        }
    }

    public String updateRefreshToken(String rawToken) {
        RefreshToken refreshToken = findByToken(rawToken)
                .orElseThrow(() -> new RuntimeException("Токен не найден"));
        String newRawToken = UUID.randomUUID().toString();
        String newHashedToken = passwordEncoder.encode(newRawToken);

        refreshToken.setToken(newHashedToken);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));

        refreshTokenRepository.save(refreshToken);

        return newRawToken;
    }





}
