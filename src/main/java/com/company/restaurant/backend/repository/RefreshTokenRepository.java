package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.RefreshToken;
import com.company.restaurant.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
    List<RefreshToken> findByUserOrderByExpiryDateAsc(User user);
    void deleteByToken(String token);
    List<RefreshToken> findByUser(User user);
    List<RefreshToken> findByUser_Id(Long userId);
    void deleteAllByUser_Id(Long userId);

}
