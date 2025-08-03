package com.company.restaurant.backend.scheduler;

import com.company.restaurant.backend.service.EmailCodeCleanupService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailCodeCleanupScheduler {

    private final EmailCodeCleanupService cleanupService;

    @Scheduled(fixedRate = 5 * 60 * 1000) // каждые 5 минут
    public void cleanUp() {
        int removed = cleanupService.clearExpiredCodes();
        if (removed > 0) {
            System.out.println("Очищено устаревших кодов подтверждения: " + removed);
        }
    }
}

