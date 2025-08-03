package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.PaymentMethodDTO;
import com.company.restaurant.backend.service.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentMethodDTO create(@RequestBody PaymentMethodDTO dto) {
        return paymentMethodService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentMethodDTO update(@PathVariable Long id, @RequestBody PaymentMethodDTO dto) {
        return paymentMethodService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        paymentMethodService.delete(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public PaymentMethodDTO getById(@PathVariable Long id) {
        return paymentMethodService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<PaymentMethodDTO> getAll() {
        return paymentMethodService.getAll();
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Page<PaymentMethodDTO> getPaged(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return paymentMethodService.getPaged(active, name, page, size, sortBy, direction);
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('CLIENT')")
    public List<PaymentMethodDTO> getAvailableMethods() {
        return paymentMethodService.getAllActive();
    }

}
