package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.StatusType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatusTypeRepository extends JpaRepository<StatusType, Long> {

    // Найти тип статуса по названию (например, ORDER, BOOKING, TABLE)
    Optional<StatusType> findByName(String name);
}
