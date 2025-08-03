package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.LoyaltyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoyaltyLevelRepository extends JpaRepository<LoyaltyLevel, Long> {
    Optional<LoyaltyLevel> findByName(String name);
    boolean existsByName(String name);
}
