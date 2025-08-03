package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Status.StatusTypeDTO;
import java.util.List;
import java.util.Optional;

public interface StatusTypeService {
    StatusTypeDTO createStatusType(StatusTypeDTO statusTypeDTO);
    List<StatusTypeDTO> getAllStatusTypes();
    Optional<StatusTypeDTO> getStatusTypeById(Long id);
    Optional<StatusTypeDTO> getStatusTypeByName(String name);
    StatusTypeDTO updateStatusType(Long id, StatusTypeDTO statusTypeDTO);
    void deleteStatusType(Long id);
}
