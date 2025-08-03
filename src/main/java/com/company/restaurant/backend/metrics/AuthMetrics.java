package com.company.restaurant.backend.metrics;

import com.company.restaurant.backend.repository.AuthHistoryRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class AuthMetrics {

    private final MeterRegistry registry;
    private final AuthHistoryRepository authHistoryRepository;

    public AuthMetrics(MeterRegistry registry, AuthHistoryRepository authHistoryRepository) {
        this.registry = registry;
        this.authHistoryRepository = authHistoryRepository;
    }

    @PostConstruct
    public void registerAuthMetrics() {
        registry.gauge("app_logins_last_month", this, v ->
                authHistoryRepository.countByStatusContentAndCreatedAtAfter("LOGIN", Instant.now().minus(30, ChronoUnit.DAYS)));

        registry.gauge("app_registrations_last_month", this, v ->
                authHistoryRepository.countByStatusContentAndCreatedAtAfter("REGISTER", Instant.now().minus(30, ChronoUnit.DAYS)));

        registry.gauge("app_logins_total", this, v ->
                authHistoryRepository.countByStatusContent("LOGIN"));

        registry.gauge("app_registrations_total", this, v ->
                authHistoryRepository.countByStatusContent("REGISTER"));
    }

}
