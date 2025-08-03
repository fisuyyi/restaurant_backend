package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.ClientRequest;
import com.company.restaurant.backend.model.RequestType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClientRequestRepository extends JpaRepository<ClientRequest, Long> {
    List<ClientRequest> findByClientId(Long clientId);
    boolean existsByRequestType(RequestType type);

    @Query("""
        SELECT cr FROM ClientRequest cr
        WHERE LOWER(cr.message) LIKE %:keyword%
           OR LOWER(cr.client.firstName) LIKE %:keyword%
           OR LOWER(cr.requestType.name) LIKE %:keyword%
    """)
    Page<ClientRequest> searchByKeyword(String keyword, Pageable pageable);



}
