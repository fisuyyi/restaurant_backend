package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelInfoDTO;
import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyProgramDTO;
import com.company.restaurant.backend.service.LoyaltyProgramService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-programs")
@RequiredArgsConstructor
public class LoyaltyProgramController {

    private final LoyaltyProgramService loyaltyProgramService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyProgramDTO> create(@RequestBody LoyaltyProgramDTO dto) {
        return ResponseEntity.ok(loyaltyProgramService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyProgramDTO> update(@PathVariable Long id, @RequestBody LoyaltyProgramDTO dto) {
        return ResponseEntity.ok(loyaltyProgramService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        loyaltyProgramService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LoyaltyProgramDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(loyaltyProgramService.getById(id));
    }

    @GetMapping("/info/{clientId}")
    @PreAuthorize("hasAnyRole('CLIENT', 'MANAGER', 'ADMIN')")
    public LoyaltyLevelInfoDTO getLoyaltyInfo(@PathVariable Long clientId) {
        return loyaltyProgramService.getLoyaltyLevelInfo(clientId);
    }


    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<LoyaltyProgramDTO>> getAll() {
        return ResponseEntity.ok(loyaltyProgramService.getAll());
    }


    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Page<LoyaltyProgramDTO>> getPaged(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Boolean active, // 👈
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "points") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return ResponseEntity.ok(loyaltyProgramService.getProgramsPaged(
                clientId, levelId, active, page, size, sortBy, direction
        ));
    }


}
