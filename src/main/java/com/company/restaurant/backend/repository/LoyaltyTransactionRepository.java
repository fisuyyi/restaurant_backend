package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.LoyaltyTransaction;
import com.company.restaurant.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Long> {
    List<LoyaltyTransaction> findByClientId(Long clientId);
    List<LoyaltyTransaction> findByClient(User client);

}
