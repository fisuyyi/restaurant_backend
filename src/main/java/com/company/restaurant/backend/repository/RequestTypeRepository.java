package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.RequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequestTypeRepository extends JpaRepository<RequestType, Long> {
    Optional<RequestType> findByNameIgnoreCase(String name);
    Page<RequestType> findByActive(boolean active, Pageable pageable);
    Page<RequestType> findByActiveAndNameContainingIgnoreCase(boolean active, String name, Pageable pageable);
    Page<RequestType> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
