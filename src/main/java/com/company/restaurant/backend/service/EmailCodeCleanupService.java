package com.company.restaurant.backend.service;

import com.company.restaurant.backend.repository.AuthDataRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailCodeCleanupService {

    private final AuthDataRepository authDataRepository;

    @Transactional
    public int clearExpiredCodes() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(10);
        return authDataRepository.clearExpiredConfirmationCodes(cutoff);
    }
}
