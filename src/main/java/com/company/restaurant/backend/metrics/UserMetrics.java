package com.company.restaurant.backend.metrics;

import com.company.restaurant.backend.repository.AuthDataRepository;
import com.company.restaurant.backend.repository.UserRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class UserMetrics {

    private final MeterRegistry registry;
    private final UserRepository userRepository;
    private final AuthDataRepository authDataRepository;

    public UserMetrics(MeterRegistry registry, UserRepository userRepository, AuthDataRepository authDataRepository) {
        this.registry = registry;
        this.userRepository = userRepository;
        this.authDataRepository = authDataRepository;
    }

    @PostConstruct
    public void initMetrics() {
        registry.gauge("app_users_total", this, value -> userRepository.count());
        registry.gauge("app_users_email_confirmed", this, value -> authDataRepository.countByEmailConfirmed(true));
    }
}
