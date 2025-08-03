package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.SessionDTO;
import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration}")
    private long refreshTokenDurationMs;

    @GetMapping("/sessions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<SessionDTO>> getSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<RefreshToken> allTokens = refreshTokenRepository.findAll();

        List<SessionDTO> sessionDTOs = allTokens.stream()
                .map(token -> {
                    var user = token.getUser();
                    var authData = user.getAuthData();

                    return new SessionDTO(
                            user.getId(),
                            user.getEmail(),
                            authData != null ? authData.getLogin() : "N/A",
                            user.getFirstName(),
                            user.getLastName(),
                            user.getMiddleName(),
                            token.getExpiryDate(),
                            refreshTokenDurationMs
                    );
                })
                .toList();

        int start = page * size;
        int end = Math.min(start + size, sessionDTOs.size());

        List<SessionDTO> content = sessionDTOs.subList(start, end);
        Page<SessionDTO> resultPage = new PageImpl<>(content, PageRequest.of(page, size), sessionDTOs.size());

        return ResponseEntity.ok(resultPage);
    }
}
