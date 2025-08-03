package com.company.restaurant.backend.service;

import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.model.User;

import java.util.Optional;

public interface IRefreshTokenService {
    RefreshToken createRefreshToken(User user);
    boolean isValid(RefreshToken refreshToken);
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
