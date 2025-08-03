package com.company.restaurant.backend.repository;

import com.company.restaurant.backend.model.Status;
import com.company.restaurant.backend.model.StatusType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface StatusRepository extends JpaRepository<Status, Long> {

    // Найти все статусы по типу
    List<Status> findByStatusType(StatusType statusType);

    // Найти статус по содержани
    Optional<Status> findByContent(String content);

    Optional<Status> findByContentAndStatusType(String content, StatusType statusType);
    Optional<Status> findByIdAndStatusType(Long id, StatusType statusType);
    List<Status> findByStatusTypeId(Long statusTypeId);


    Page<Status> findByStatusTypeId(Long statusTypeId, Pageable pageable);

}
