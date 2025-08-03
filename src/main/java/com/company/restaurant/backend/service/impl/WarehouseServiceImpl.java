package com.company.restaurant.backend.service.impl;

import com.company.restaurant.backend.dto.Warehouse.WarehouseDTO;
import com.company.restaurant.backend.exception.ResourceNotFoundException;
import com.company.restaurant.backend.model.MeasurementUnit;
import com.company.restaurant.backend.model.Warehouse;
import com.company.restaurant.backend.repository.MeasurementUnitRepository;
import com.company.restaurant.backend.repository.WarehouseRepository;
import com.company.restaurant.backend.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final MeasurementUnitRepository unitRepository;

    @Override
    public WarehouseDTO create(WarehouseDTO dto) {
        if (warehouseRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить продукт, он используется в блюдах");
        }


        MeasurementUnit unit = unitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));

        Warehouse entity = new Warehouse();
        entity.setName(dto.getName());
        entity.setQuantity(dto.getQuantity());
        entity.setMinQuantity(dto.getMinQuantity());
        entity.setLastUpdated(LocalDateTime.now());
        entity.setUnit(unit);

        return toDto(warehouseRepository.save(entity));
    }

    @Override
    public WarehouseDTO update(Long id, WarehouseDTO dto) {
        Warehouse entity = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден"));

        if (!entity.getName().equalsIgnoreCase(dto.getName())
                && warehouseRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Продукт с таким названием уже существует");
        }



        MeasurementUnit unit = unitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));

        entity.setName(dto.getName());
        entity.setQuantity(dto.getQuantity());
        entity.setMinQuantity(dto.getMinQuantity());
        entity.setLastUpdated(LocalDateTime.now());
        entity.setUnit(unit);

        return toDto(warehouseRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        Warehouse entity = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден"));

        if (entity.getIngredients() != null && !entity.getIngredients().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя удалить продукт, он используется в блюдах");
        }

        warehouseRepository.delete(entity);
    }

    @Override
    public WarehouseDTO getById(Long id) {
        return warehouseRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден"));
    }

    @Override
    public List<WarehouseDTO> getAll() {
        return warehouseRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<WarehouseDTO> getPaged(String name, Long unitId,
                                       Double quantityMin, Double quantityMax,
                                       Double minQuantityMin, Double minQuantityMax,
                                       LocalDateTime updatedAfter, LocalDateTime updatedBefore,
                                       int page, int size, String sortBy, String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        List<WarehouseDTO> filtered = warehouseRepository.findAll().stream()
                .filter(w -> name == null || w.getName().toLowerCase().contains(name.toLowerCase()))
                .filter(w -> unitId == null || w.getUnit().getId().equals(unitId))
                .filter(w -> quantityMin == null || w.getQuantity() >= quantityMin)
                .filter(w -> quantityMax == null || w.getQuantity() <= quantityMax)
                .filter(w -> minQuantityMin == null || w.getMinQuantity() >= minQuantityMin)
                .filter(w -> minQuantityMax == null || w.getMinQuantity() <= minQuantityMax)
                .filter(w -> updatedAfter == null || w.getLastUpdated().isAfter(updatedAfter))
                .filter(w -> updatedBefore == null || w.getLastUpdated().isBefore(updatedBefore))
                .map(this::toDto)
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<WarehouseDTO> content = (start > end) ? List.of() : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
    }

    private WarehouseDTO toDto(Warehouse entity) {
        WarehouseDTO dto = new WarehouseDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setQuantity(entity.getQuantity());
        dto.setMinQuantity(entity.getMinQuantity());
        dto.setLastUpdated(entity.getLastUpdated());
        dto.setUnitId(entity.getUnit().getId());
        return dto;
    }


    @Override
    public WarehouseDTO increaseQuantity(Long id, double amount) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Увеличение должно быть больше 0");
        }

        Warehouse entity = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден"));

        entity.setQuantity(entity.getQuantity() + amount);
        entity.setLastUpdated(LocalDateTime.now());

        return toDto(warehouseRepository.save(entity));
    }

    @Override
    public WarehouseDTO decreaseQuantity(Long id, double amount) {
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Увеличение должно быть больше 0");
        }

        Warehouse entity = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Продукт не найден"));

        if (entity.getQuantity() < amount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недостаточно продукта на складе");
        }

        entity.setQuantity(entity.getQuantity() - amount);
        entity.setLastUpdated(LocalDateTime.now());

        return toDto(warehouseRepository.save(entity));
    }

}
