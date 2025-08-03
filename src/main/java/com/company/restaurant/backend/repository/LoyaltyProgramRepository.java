package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.LoyaltyLevel;
import com.company.restaurant.backend.model.LoyaltyProgram;
import com.company.restaurant.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoyaltyProgramRepository extends JpaRepository<LoyaltyProgram, Long> {
    Optional<LoyaltyProgram> findByClient(User client);
    boolean existsByClient(User client);
    boolean existsByClientId(Long clientId);
    boolean existsByLevel(LoyaltyLevel level);
    Optional<LoyaltyProgram> findByClientId(Long userId);
}
