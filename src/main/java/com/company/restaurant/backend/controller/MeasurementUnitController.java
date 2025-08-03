package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitDTO;
import com.company.restaurant.backend.dto.Warehouse.MeasurementUnitCreateDTO;
import com.company.restaurant.backend.service.MeasurementUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/measurement-units")
@RequiredArgsConstructor
public class MeasurementUnitController {

    private final MeasurementUnitService measurementUnitService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MeasurementUnitDTO> create(@Valid @RequestBody MeasurementUnitCreateDTO dto) {
        return ResponseEntity.ok(measurementUnitService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MeasurementUnitDTO> update(@PathVariable Long id, @Valid @RequestBody MeasurementUnitCreateDTO dto) {
        return ResponseEntity.ok(measurementUnitService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        measurementUnitService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MeasurementUnitDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(measurementUnitService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<MeasurementUnitDTO>> getAll() {
        return ResponseEntity.ok(measurementUnitService.getAll());
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Page<MeasurementUnitDTO>> getPaged(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return ResponseEntity.ok(
                measurementUnitService.getPaged(name, page, size, sortBy, direction)
        );
    }
}

