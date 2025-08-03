package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.AuthData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AuthDataRepository extends JpaRepository<AuthData, Long> {
    Optional<AuthData> findByLogin(String login);
    Optional<AuthData> findByUserId(Long userId);

    @Modifying
    @Query("UPDATE AuthData a SET a.emailConfirmationCode = null, a.emailCodeSentAt = null WHERE a.emailConfirmed = false AND a.emailCodeSentAt < :expirationTime")
    int clearExpiredConfirmationCodes(@Param("expirationTime") LocalDateTime expirationTime);


    long countByEmailConfirmed(boolean confirmed);

    Optional<AuthData> findByUser_Email(String email);
    Optional<AuthData> findByUser_Id(Long userId);

}
