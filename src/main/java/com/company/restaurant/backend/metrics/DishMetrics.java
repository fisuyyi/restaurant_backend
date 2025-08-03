package com.company.restaurant.backend.metrics;

import com.company.restaurant.backend.repository.DishRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class DishMetrics {

    private final MeterRegistry registry;
    private final DishRepository dishRepository;

    public DishMetrics(MeterRegistry registry, DishRepository dishRepository) {
        this.registry = registry;
        this.dishRepository = dishRepository;
    }

    @PostConstruct
    public void registerDishMetrics() {
        registry.gauge("app_dishes_unavailable", this, value -> dishRepository.countByAvailableFalse());
        registry.gauge("app_dishes_total", this, value -> dishRepository.count());

    }
}
