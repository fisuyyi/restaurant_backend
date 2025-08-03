package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    List<User> findByIsActiveTrue();
    Page<User> findByRole_NameIgnoreCase(String roleName, Pageable pageable);


    @Query("""
    SELECT u FROM User u
    WHERE 
        LOWER(CONCAT(u.lastName, ' ', u.firstName, ' ', COALESCE(u.middleName, ''))) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR u.phone LIKE CONCAT('%', :keyword, '%')
""")
    Page<User> findByFullNameOrPhoneOrEmail(@Param("keyword") String keyword, Pageable pageable);

}
