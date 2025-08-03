package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    Optional<PaymentMethod> findByName(String name);

    Page<PaymentMethod> findByActive(Boolean active, Pageable pageable);
    Page<PaymentMethod> findByActiveAndNameContainingIgnoreCase(Boolean active, String name, Pageable pageable);
    Page<PaymentMethod> findByNameContainingIgnoreCase(String name, Pageable pageable);
    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<PaymentMethod> findByActiveTrue();

}
