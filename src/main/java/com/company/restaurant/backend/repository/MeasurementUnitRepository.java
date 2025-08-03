package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.MeasurementUnit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MeasurementUnitRepository extends JpaRepository<MeasurementUnit, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<MeasurementUnit> findByNameIgnoreCase(String name);
}
