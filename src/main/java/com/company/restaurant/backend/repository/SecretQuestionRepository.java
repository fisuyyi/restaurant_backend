package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.SecretQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecretQuestionRepository extends JpaRepository<SecretQuestion, Long> {
}
