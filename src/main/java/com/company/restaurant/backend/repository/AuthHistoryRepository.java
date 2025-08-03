package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.AuthHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface AuthHistoryRepository extends JpaRepository<AuthHistory, Long>, JpaSpecificationExecutor<AuthHistory> {
    long countByStatusContentAndCreatedAtAfter(String status, Instant after);
    long countByStatusContent(String status);

}


