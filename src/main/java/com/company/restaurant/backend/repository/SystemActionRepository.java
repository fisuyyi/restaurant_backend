package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.SystemAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemActionRepository extends JpaRepository<SystemAction, Long> {
}
