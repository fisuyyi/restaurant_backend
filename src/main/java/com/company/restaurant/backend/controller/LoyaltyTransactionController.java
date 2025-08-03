package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.LoyaltyProgram.LoyaltyTransactionDTO;
import com.company.restaurant.backend.service.LoyaltyTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/loyalty-transactions")
@RequiredArgsConstructor
public class LoyaltyTransactionController {

    private final LoyaltyTransactionService loyaltyTransactionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyTransactionDTO> create(@RequestBody LoyaltyTransactionDTO dto) {
        return ResponseEntity.ok(loyaltyTransactionService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoyaltyTransactionDTO> update(@PathVariable Long id, @RequestBody LoyaltyTransactionDTO dto) {
        return ResponseEntity.ok(loyaltyTransactionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        loyaltyTransactionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<LoyaltyTransactionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(loyaltyTransactionService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<LoyaltyTransactionDTO>> getAll() {
        return ResponseEntity.ok(loyaltyTransactionService.getAll());
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Page<LoyaltyTransactionDTO>> getTransactionsPaged(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) Boolean isCredit,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dateTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        return ResponseEntity.ok(loyaltyTransactionService.getTransactionsPaged(
                clientId, orderId, isCredit, page, size, sortBy, direction
        ));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<LoyaltyTransactionDTO>> getMyTransactions(Authentication authentication) {
        String login = authentication.getName();
        return ResponseEntity.ok(loyaltyTransactionService.getByClientLogin(login));
    }


}
