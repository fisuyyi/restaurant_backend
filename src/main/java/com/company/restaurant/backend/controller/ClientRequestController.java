package com.company.restaurant.backend.controller;

import com.company.restaurant.backend.dto.ClientRequestDTO;
import com.company.restaurant.backend.service.ClientRequestService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client-requests")
public class ClientRequestController {

    private final ClientRequestService clientRequestService;

    public ClientRequestController(ClientRequestService clientRequestService) {
        this.clientRequestService = clientRequestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientRequestDTO> createRequest(@RequestBody @Valid ClientRequestDTO dto) {
        return ResponseEntity.ok(clientRequestService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN', 'MANAGER')")
    public ResponseEntity<ClientRequestDTO> updateRequest(@PathVariable Long id,
                                                          @RequestBody @Valid ClientRequestDTO dto) {
        return ResponseEntity.ok(clientRequestService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {
        clientRequestService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<ClientRequestDTO> updateStatus(@PathVariable Long id,
                                                         @RequestParam Long statusId) {
        return ResponseEntity.ok(clientRequestService.updateStatus(id, statusId));
    }

    @PatchMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('MANAGER', 'WAITER')")
    public ResponseEntity<ClientRequestDTO> respondToRequest(@PathVariable Long id,
                                                             @RequestParam String response) {
        return ResponseEntity.ok(clientRequestService.respond(id, response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Page<ClientRequestDTO>> getAllRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String keyword
    ) {
        return ResponseEntity.ok(clientRequestService.getAll(page, size, sortBy, direction, keyword));
    }
}
