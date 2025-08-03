package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Status.StatusDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;


public interface StatusService {
    StatusDTO createStatus(StatusDTO statusDTO);
    Optional<StatusDTO> getStatusById(Long id);
    StatusDTO updateStatus(Long id, StatusDTO statusDTO);
    void deleteStatus(Long id);
    Page<StatusDTO> getAllStatuses(int page, int size, String sortBy, String direction);
    Page<StatusDTO> getStatusesByStatusType(Long statusTypeId, int page, int size, String sortBy, String direction);
}
