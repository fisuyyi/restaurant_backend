package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.Status.StatusTypeDTO;
import com.company.restaurant.backend.service.StatusTypeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/status-types")
public class StatusTypeController {

    private final StatusTypeService statusTypeService;

    public StatusTypeController(StatusTypeService statusTypeService) {
        this.statusTypeService = statusTypeService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusTypeDTO> createStatusType(@Valid @RequestBody StatusTypeDTO statusTypeDTO) {
        return ResponseEntity.ok(statusTypeService.createStatusType(statusTypeDTO));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<StatusTypeDTO>> getAllStatusTypes() {
        return ResponseEntity.ok(statusTypeService.getAllStatusTypes());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<StatusTypeDTO> getStatusTypeById(@PathVariable Long id) {
        return statusTypeService.getStatusTypeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<StatusTypeDTO> getStatusTypeByName(@PathVariable String name) {
        return statusTypeService.getStatusTypeByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatusTypeDTO> updateStatusType(@PathVariable Long id, @Valid @RequestBody StatusTypeDTO statusTypeDTO) {
        return ResponseEntity.ok(statusTypeService.updateStatusType(id, statusTypeDTO));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStatusType(@PathVariable Long id) {
        statusTypeService.deleteStatusType(id);
        return ResponseEntity.noContent().build();
    }
}
