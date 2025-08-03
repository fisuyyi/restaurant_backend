package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyLevelDTO;
import com.company.restaurant.backend.service.LoyaltyLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-levels")
@RequiredArgsConstructor
public class LoyaltyLevelController {

    private final LoyaltyLevelService loyaltyLevelService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyLevelDTO> create(@RequestBody LoyaltyLevelDTO dto) {
        return ResponseEntity.ok(loyaltyLevelService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyLevelDTO> update(@PathVariable Long id, @RequestBody LoyaltyLevelDTO dto) {
        return ResponseEntity.ok(loyaltyLevelService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        loyaltyLevelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LoyaltyLevelDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(loyaltyLevelService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<LoyaltyLevelDTO>> getAll() {
        return ResponseEntity.ok(loyaltyLevelService.getAll());
    }
}
