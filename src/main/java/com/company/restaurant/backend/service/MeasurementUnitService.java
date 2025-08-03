package com.company.restaurant.backend.service;

import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitDTO;
import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitCreateDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MeasurementUnitService {
    MeasurementUnitDTO create(MeasurementUnitCreateDTO dto);
    MeasurementUnitDTO update(Long id, MeasurementUnitCreateDTO dto);
    void delete(Long id);
    MeasurementUnitDTO getById(Long id);
    List<MeasurementUnitDTO> getAll();
    Page<MeasurementUnitDTO> getPaged(String nameFilter, int page, int size, String sortBy, String direction);
}
