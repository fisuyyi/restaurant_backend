package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.RequestTypeDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RequestTypeService {
    RequestTypeDTO create(RequestTypeDTO dto);
    RequestTypeDTO update(Long id, RequestTypeDTO dto);
    void delete(Long id);
    RequestTypeDTO getById(Long id);
    List<RequestTypeDTO> getAll();
    Page<RequestTypeDTO> getPaged(Boolean active, String name, int page, int size, String sortBy, String direction);
}
