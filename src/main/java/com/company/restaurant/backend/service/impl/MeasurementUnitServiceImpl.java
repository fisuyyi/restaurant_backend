package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitDTO;
import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitCreateDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.MeasurementUnit;
import com.company.restaurant.backend.repository.MeasurementUnitRepository;
import com.company.restaurant.backend.service.MeasurementUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeasurementUnitServiceImpl implements MeasurementUnitService {

    private final MeasurementUnitRepository measurementUnitRepository;

    @Override
    public MeasurementUnitDTO create(MeasurementUnitCreateDTO dto) {
        if (measurementUnitRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Единица измерения с таким названием уже существует");
        }

        MeasurementUnit unit = new MeasurementUnit();
        unit.setName(dto.name());

        return toDto(measurementUnitRepository.save(unit));
    }

    @Override
    public MeasurementUnitDTO update(Long id, MeasurementUnitCreateDTO dto) {
        MeasurementUnit unit = measurementUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));

        // Проверка на дублирующее имя (если оно изменилось)
        if (!unit.getName().equalsIgnoreCase(dto.name())
                && measurementUnitRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Единица измерения с таким названием уже существует");
        }

        unit.setName(dto.name());
        return toDto(measurementUnitRepository.save(unit));
    }

    @Override
    public void delete(Long id) {
        MeasurementUnit unit = measurementUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));

        if ((unit.getIngredients() != null && !unit.getIngredients().isEmpty())
                || (unit.getWarehouseItems() != null && !unit.getWarehouseItems().isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить единицу измерения, так как она используется");
        }

        measurementUnitRepository.delete(unit);
    }

    @Override
    public MeasurementUnitDTO getById(Long id) {
        return measurementUnitRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));
    }

    @Override
    public List<MeasurementUnitDTO> getAll() {
        return measurementUnitRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<MeasurementUnitDTO> getPaged(String nameFilter, int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        List<MeasurementUnitDTO> filtered = measurementUnitRepository.findAll().stream()
                .filter(unit -> nameFilter == null || unit.getName().toLowerCase().contains(nameFilter.toLowerCase()))
                .map(this::toDto)
                .sorted((u1, u2) -> {
                    if (sortBy.equals("name")) {
                        return direction.equalsIgnoreCase("desc")
                                ? u2.getName().compareToIgnoreCase(u1.getName())
                                : u1.getName().compareToIgnoreCase(u2.getName());
                    } else if (sortBy.equals("id")) {
                        return direction.equalsIgnoreCase("desc")
                                ? Long.compare(u2.getId(), u1.getId())
                                : Long.compare(u1.getId(), u2.getId());
                    }
                    return 0;
                })
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<MeasurementUnitDTO> content = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
    }

    private MeasurementUnitDTO toDto(MeasurementUnit unit) {
        MeasurementUnitDTO dto = new MeasurementUnitDTO();
        dto.setId(unit.getId());
        dto.setName(unit.getName());
        return dto;
    }
}
